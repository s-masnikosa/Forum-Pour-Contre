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
*	Class Influencer
*	Un utilisateur qui influence les autres en envoyant son avis en masse
*/
public class Influencer extends User{

	/**
	*	Constructeur
	*/
	public Influencer() throws RemoteException{
	}
	
	/**
	*	L'influenceur ne donne pas de preuves
	*
	*	@return null
	*/
	@Override
	public Integer getProof(){
		return null;
	}
	
	
	/**
	*	Ce override est là pour baisser le facteur d'influence des autres User lorsqu'ils sont défini
	*	
	*	@param uid le User dont on cherche le facteur d'influence
	*	@return le facteur d'influence du User
	*/
	@Override
	public Double getInfluence(UUID uid){
	
		if(! influenceFactor.containsKey(uid))
			this.influenceFactor.put(uid, Double.valueOf(rand.nextDouble() * 0.2));
		return influenceFactor.get(uid);
	
	}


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
					System.out.println("Commande non reconnu\njava Influencer --delay=<INT>\n     Influencer --sname=<String>");
					return;
			}
		}
	
		try{
			// Connexion au serveur
			Registry registry = LocateRegistry.getRegistry("127.0.0.1");
			TopicService stub = (TopicService) registry.lookup("Server");
			
			Influencer I = new Influencer();
			
			stub.addListener(I);
			
			// Thread qui va envoyer des avis en masse aux autres User
			ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(() -> {
            try {
            		String topic = I.getRandomTopic();
            		double d = I.getTopicOpinion(topic).doubleValue();
            		for( TopicMonitor t : stub.getUserList()){
            			stub.influence(t, I.getUUID(), topic, d);
            		}
            } catch (Exception e) {
                executor.shutdown();
            }
        }, 2, delay, TimeUnit.SECONDS);
			
		}catch(Exception e){
			e.printStackTrace();
		}
	
	}

}
