import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.rmi.registry.Registry;
import java.rmi.registry.LocateRegistry;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.io.Serializable;


/**
*	Class User
*	C'est un utilisateur pouvant se connecter au réseau et communiquer avec d'autres User
* On utilise le protocole RMI pour sa facilité de prise en main
*/

public class User extends UnicastRemoteObject implements TopicMonitor {

	/**
	*		Les attributs de la class
	*
	*	@param lTopic une HashMap avec un topic pour clé et un avis dessus en valeur
	*	@param UUID une manière de différencier les différents Users
	*	@param influenceFactor une HashMap définissant l'influence des autres utilisateurs sur celui-ci
	*	@param rand un random
	*/

	protected Map<String, Double> lTopic = new HashMap<>();
	protected UUID uid = UUID.randomUUID();
	protected Map<UUID, Double> influenceFactor = new HashMap<>();
	protected Random rand = new Random();

	/**
	*	Constructeur
	*/
	public User() throws RemoteException{
	}
	
	/**
	*	Permet l'ajout d'un nouveau topic et l'émission d'un avis
	* La synchronization évite les erreurs d'accès simultané au même emplacement de la HashMap
	*
	*	@param t le texte servant de topic
	*/
	@Override
	public synchronized void addTopic(String t){
		this.lTopic.put(t, Double.valueOf(rand.nextDouble()));
		System.out.println("Nouveau topic : "+t+"\nAvis : "+ Double.valueOf(this.lTopic.get(t)));
	}
	
	
	/**
	* @return le UUID du User
	*/
	@Override
	public UUID getUUID(){ return uid; }
	
	
	/**
	*	Renvoie l'influence qu'a un autre utilisateur sur celui-ci, s'il n'en a pas, elle est générée 
	*
	*	@param uid Un autre utilisateur
	* @return l'influence de uid sur le User
	*/
	public Double getInfluence(UUID uid){
	
		if(! influenceFactor.containsKey(uid))
			this.influenceFactor.put(uid, Double.valueOf(rand.nextDouble()));
		return influenceFactor.get(uid);
	
	}
	
	/**
	*	Renvoie l'opinion du User sur un topic précis, s'il n'en a pas, elle est généré
	*
	*	@param t le topic
	*	@return l'opinion sur le topic
	*/
	@Override
	public Double getTopicOpinion(String t){
		if(! lTopic.containsKey(t))
			addTopic(t);
		return lTopic.get(t);
	}
	
	/**
	*	On set l'opinion du User sur un sujet
	* On synchronize pour éviter de changer une opinion en même temps qu'une autre
	*
	*	@param t le topic
	*	@param d opinion
	*/
	@Override
	public synchronized void setTopicOpinion(String t, Double d){
		lTopic.replace(t, d);
	}
	
	/**
	*	Est invoqué lorsqu'un autre User cherche à changer l'opinion du User sur un topic
	*
	*	@param uid le UUID de l'autre User
	*	@param t le topic
	*	@param d son opinion
	*/
	@Override
	public void influence(UUID uid, String t, double d){
		double op = getTopicOpinion(t).doubleValue();
		double inf = getInfluence(uid).doubleValue();
		
		setTopicOpinion(t, Double.valueOf(op + ((d - op) * inf)) );
		
		System.out.println("[Influencé] " + t + "\nAvis : " + lTopic.get(t) + "\n");
	}
	
	
	/**
	*	Est invoquée lorqu'un CT demande une preuve
	*
	*	@return un entier aléatoire
	*/
	@Override
	public Integer getProof(){
		return Integer.valueOf(rand.nextInt());
	}
	
	
	/**
	*	Permet de choisir un topic au hasard
	*
	*	@return un topic
	*/
	@Override
	public String getRandomTopic(){
		return (String)lTopic.keySet().toArray()[rand.nextInt(lTopic.size())];
	}
	
	
	/**
	*	Permet de savoir si le User est ouvert à parler avec un Consensus Finder
	*
	*	@return un boolean au hasard
	*/
	@Override
	public boolean consensus(){ return rand.nextBoolean(); }


	/**
	*	Le main
	*/
	public static void main(String args[]){
		// le delay en seconde attendu avant d'envoyer son avis sur un sujet à un User
		int delay = 3;
		// Le nom du server
		String sname = "Server";
		
		// les paramètres pouvant être défini dans la commande : --delay=, --sname=
		for (int i = 0; i < args.length; i++){
			String tmp[] = args[i].split("=");
			switch(tmp[0]){
				case "--delay" :
					delay = Integer.valueOf(tmp[1]).intValue();
					if(delay < 1) delay = 1;
					break;
				case "--sname" :
					sname = tmp[1];
					break;
				default :
					System.out.println("Commande non reconnu\njava --delay=<INT>\n     --sname=<String>");
					return;
			}
		}
	
		try{
			// Connection au serveur
			Registry registry = LocateRegistry.getRegistry("127.0.0.1");
			TopicService stub = (TopicService) registry.lookup(sname);
			
			User U = new User();
			
			stub.addListener(U);
			
			// Thread qui va envoyer des avis aux autres User
			ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(() -> {
            try {
            		// Choisie un topic au hasard
            		String topic = U.getRandomTopic();
            		//Envoie son opinion sur le sujet à un Agent au hasard
                stub.influence(stub.getRandomUser(), U.getUUID(), topic, Double.valueOf(U.getTopicOpinion(topic)));
            } catch (Exception e) {
                executor.shutdown();
            }
        }, 5, delay, TimeUnit.SECONDS);
			
		}catch(Exception e){
			e.printStackTrace();
		}
	
	}

}
