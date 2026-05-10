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
*	Class ConsFind
*	Associe 2 utilisateurs pour les faire trouver un point d'entente sur un sujet
* On a choisie d'utiliser le protocole RMI pour faciliter le transert d'information entre les Agents
*/
public class ConsFind{

	public static void main(String args[]){
		// le delay en seconde attendu avant de chercher une paire de User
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
					System.out.println("Commande non reconnu\njava ConsFind --delay=<INT>\n     ConsFind --sname=<String>");
					return;
			}
		}
	
		try{
			// Connexion au serveur
			Registry registry = LocateRegistry.getRegistry("127.0.0.1");
			TopicService stub = (TopicService) registry.lookup(sname);
			
			// La loop pour trouver des User
			ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(() -> {
            try {
            	TopicMonitor t1;
							TopicMonitor t2;
            	
            	// On cherche un User voulant bien trouver un consensus (une chance sur deux)
            	do{
            		t1 = stub.getRandomUser();
            	}while(t1.consensus());
            	
            	// On prend un topic au hasard sur lequel il a une opinion
            	String topic = t1.getRandomTopic();	
            	
            	// On trouve un deuxième User voulant bien trouver un consensus
            	do{
            		t2 = stub.getRandomUser();
            	}while(t2.consensus());
            	
            	// Etant donnee qu'ils ont tout les deux accepté, on fait la moyenne de leurs opinions
            	double op = (t1.getTopicOpinion(topic) + t2.getTopicOpinion(topic)) / 2; 
            	
            	t1.setTopicOpinion(topic, op);
            	t2.setTopicOpinion(topic, op);
            	
            	// Puis on l'annonce
            	System.out.println(t1.getUUID() + " et " + t2.getUUID() + " ont trouvé un accord sur : " + topic);
            		
            } catch (Exception e) {
                executor.shutdown();
            }
        }, 5, delay, TimeUnit.SECONDS);
			
			
		}catch(Exception e){
			e.printStackTrace();
		}
	
	}

}
