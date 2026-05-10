import java.rmi.registry.Registry;
import java.rmi.registry.LocateRegistry;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
*	Class Server
*	Il est le pilier du réseau, Il catalogue les connexions et permet la communication entre les différents Agents
*	On a choisie d'utiliser le protocole RMI dû a sa simplicité
*/
public class Server implements TopicService {

	/**
	*	Les attributs de la class Server
	*
	*	@param uuids la HashMap des UUID lié à un TopicMonitor
	*	@param listeners la liste des Users connecté
	* @param rand un random
	*/
	private Map<UUID, TopicMonitor> uuids = new HashMap<>(); 
	private List<TopicMonitor> listeners = new ArrayList<>();
	private Random rand = new Random();
	
	
	/**
	*	Constructeur
	*/
	public Server(){}
	
	/**
	*	Permet l'envoie des topics à tout les utilisateur 
	*
	*	@param topic le sujet à envoyer
	*/
	@Override
	public void addTopic(String topic){
	
		System.out.println("Nouveau topic ajouté : " + topic);
		
		for(TopicMonitor tm : listeners){
			try{
				tm.addTopic(topic);
			}catch(RemoteException e){
				e.printStackTrace();
			}
		}
		
	}
	
	/**
	*	Ajoute un User à la liste des listeners
	*	
	*
	*	@param tm le User, interface de communication
	*/
	@Override
	public synchronized void addListener(TopicMonitor tm){	
		try{
			listeners.add(tm);
			uuids.put(tm.getUUID(), tm);
			System.out.println(tm.getUUID().toString() + " s'est connecté");
		}catch (RemoteException e){
			e.printStackTrace();
		} 
	}
	
	/**
	*	Renvoie un User au hasard dans la liste listeners
	*
	*	@return l'interface d'un User
	*/
	@Override
	public TopicMonitor getRandomUser(){
		return listeners.get(rand.nextInt(listeners.size()));
	}
	
	
	/**
	*	Renvoie la liste des User
	*
	*	@return listeners la liste des utilisateurs
	*/
	@Override
	public List<TopicMonitor> getUserList(){
		return listeners;
	}
	
	/**
	*	Renvoie l'interface d'un User à partir de son UUID  
	*
	*	@param uid le UUID d'un utilisateur
	*	@return son interface de communication
	*/
	@Override
	public TopicMonitor getTM(UUID uid){
		return uuids.get(uid);
	}
	
	/**
	*	Influence un User après la demande d'un autre
	*
	*	@param tm l'interface du User à influencer
	*	@param uid le UUID de la source
	*	@param topic le sujet
	*	@param d l'opinion
	*/
	@Override
	public void influence(TopicMonitor tm, UUID uid, String topic, double d){
		try{
			tm.influence(uid, topic, d);
		}catch(RemoteException e){
			e.printStackTrace();
		}
	}
	
	/**
	*	Fais le pont entre les Critical Thinker demandant une preuve à un autre User 
	*
	*	@param uid le destinataire de la demande
	*	@return la preuve ou null
	*/
	@Override
	public Integer getProof(UUID uid){
		try{
			return uuids.get(uid).getProof();
		}catch(RemoteException e){
			e.printStackTrace();
		}
		return null;
	}
	
	/**
	*	le main
	*/
	public static void main(String args[]){
		
		// port 
		int port = 12345;
		// nom du server
		String sname = "Server";
		
		// lecture des paramètres
		for(int i = 0; i < args.length; i++){
			
			String tmp[] = args[i].split("=");
			
			switch(tmp[0]){
				case "--port":
					port = Integer.valueOf(tmp[1]).intValue();
					if(port < 1024 || port > 65565){
						System.out.println("Erreur : --port=[1024-65565]");
						return;
					}
					break;
				case "--sname":
					sname = tmp[1];
					break;
			  default :
					System.out.println("La commande n'est pas reconnu");
					return;
			}
			
		}
	
		try{
			
			//Ouverture du Serveur
			
			Server server = new Server();
			
			TopicService stub = (TopicService) UnicastRemoteObject.exportObject(server, port);	
			
			Registry registry = LocateRegistry.getRegistry();
						
			System.out.println("balise #3");
			
			registry.bind(sname, stub);
			
			System.out.println("Server : ready");
		
		}catch(Exception e){
			e.printStackTrace();
		}
	
	}
	
}
