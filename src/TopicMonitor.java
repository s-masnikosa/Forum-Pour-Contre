import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;


/**
*	Interface TopicMonitor
*	Elle permet aux objets l'ayant implémenté d'avoir leur méthode invocable par d'autres 
*	Celle-ci permet d'appeler des méthodes des User/Influencer/CritThink depuis un autre Thread
*/
public interface TopicMonitor extends Remote{

	void addTopic(String t) throws RemoteException;
	
	UUID getUUID() throws RemoteException;
	
	Double getTopicOpinion(String t) throws RemoteException; 
	
	void influence(UUID uid, String t, double d) throws RemoteException;
	
	Integer getProof() throws RemoteException;
	
	void setTopicOpinion(String t, Double d) throws RemoteException;
	
	boolean consensus() throws RemoteException;
	
	String getRandomTopic() throws RemoteException;

}
