import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;

/**
*	Interface TopicService
*	Elle permet aux objets l'ayant implémenté d'avoir leur méthode invocable par d'autres 
* Celle-ci permet d'appeler des méthodes du Serveur depuis un autre Thread
*/
public interface TopicService extends Remote{

	void addTopic(String topic) throws RemoteException;
	
	void addListener(TopicMonitor tm) throws RemoteException;
	
	TopicMonitor getRandomUser() throws RemoteException;
		
	TopicMonitor getTM(UUID uid) throws RemoteException;

	List<TopicMonitor> getUserList() throws RemoteException;
	
	void influence(TopicMonitor tm, UUID uid, String topic, double d) throws RemoteException;
	
	Integer getProof(UUID uid) throws RemoteException;

}
