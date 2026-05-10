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
*	Class Critical Thinker
*	Un user qui ne se laisse pas avoir, il demande une preuve avant de prendre une opinion en compte
*	On utilise le protocole RMI pour sa facilité de prise en main
*/
public class CritThink extends User{

	/**
	*	Les attributs de la class
	*
	*	@param evidence qui permet de vérifier une information
	*	@param stub un lien avec le Server, plus simple pour obtenir les preuves bizarrement
	*/
	private int evidence;
	private TopicService stub;

	/**
	*	Constructeur
	*/
	public CritThink(TopicService stub, int evidence) throws RemoteException{
		this.stub = stub;
		this.evidence = evidence;
	}
	
	/**
	*	Vérifie d'abord l'information en demandant une preuve, si elle est valide, alors l'opinion est prise en compte 
	*
	*	@param uid le UUID de l'autre User
	*	@param t le topic
	*	@param d son opinion
	*/
	@Override
	public void influence(UUID uid, String t, double d){
		
		try{
			Integer proof = stub.getProof(uid);
		
			if(	proof == null || proof.intValue() % this.evidence != 0 )
				return;
		
			double op = getTopicOpinion(t).doubleValue();
			double inf = getInfluence(uid).doubleValue();
			
			setTopicOpinion(t, Double.valueOf(op + ((d - op) * inf)) );
			
			System.out.println("[Influencé] " + t + "\nAvis : " + lTopic.get(t) + "\n");
		
		}catch(RemoteException e){
			e.printStackTrace();
		}
	
	}

	public static void main(String args[]){
		
		// le delay en seconde attendu avant d'envoyer son avis sur un sujet à un User
		int delay = 3;
		// Le nom du server
		String sname = "Server";
		// La condition de validation
		int evidence = new Random().nextInt(10);
		
		// les paramètres pouvant être défini dans la commande : --delay=, --sname=, --proof=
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
				case "--proof" :
					evidence = Integer.valueOf(tmp[1]).intValue();
				default :
					System.out.println("Commande non reconnu\njava CritThink --delay=<INT>\n     CritThink --sname=<String>\n     CritThink --proof=<INT>");
					return;
			}
		}
		
		try{
			// Connection au serveur
			Registry registry = LocateRegistry.getRegistry("127.0.0.1");
			TopicService stub = (TopicService) registry.lookup(sname);
			
			CritThink CT = new CritThink(stub, evidence);
			
			stub.addListener(CT);
			
			// Thread qui va envoyer des avis aux autres User
			ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(() -> {
            try {
            		String topic = CT.getRandomTopic();
                stub.influence(stub.getRandomUser(), CT.getUUID(), topic, Double.valueOf(CT.getTopicOpinion(topic)));
            } catch (Exception e) {
                executor.shutdown();
            }
        }, 5, delay, TimeUnit.SECONDS);
			
		}catch(Exception e){
			e.printStackTrace();
		}
	
		
	}

}
