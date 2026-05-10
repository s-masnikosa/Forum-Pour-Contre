import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.*;

/**
*	Class Proposer
*	Cet object se charge d'ajouter un nouveau topic de discussion pour les Agents 
*
*	On a choisie d'utiliser le protocole RMI pour faciliter le transfert de donnée vers le serveur
*/
public class Proposer{

	public static void main(String args[]){
		
		if(args.length < 1){
			
			System.err.println("java Proposer --topic=\"Le sujet de votre choix\"");
		
			return;
		}
		// Le nom du server
		String sname = "Server";
		// Le topic envoyé
		String topic = null;
		
		// les paramètres pouvant être défini dans la commande : --delay=, --sname=
		for (int i = 0; i < args.length; i++){
			String tmp[] = args[i].split("=");
			switch(tmp[0]){
				case "--topic" :
					topic = tmp[1];
					break;
				case "--sname" :
					sname = tmp[1];
					break;
				default :
					System.err.println("Commande non reconnu\njava --delay=<INT>\n     --sname=<String>");
					return;
			}
		}
		
		if(topic == null) {
			System.err.println("java Proposer --topic=\"Le sujet de votre choix\"");
			
			return;
			
		}
		
		try {
			// Connexion au serveur
			Registry registry = LocateRegistry.getRegistry("127.0.0.1");
			TopicService stub = (TopicService) registry.lookup(sname);
			// Envoie du nouveau topic de discussion au Serveur
			stub.addTopic(topic);
			
		}catch(Exception e){
			e.printStackTrace();
		}
	
	}

}
