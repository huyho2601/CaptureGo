package Connection;

public class InvalidPortException extends Exception{
    public InvalidPortException(String port){
        System.out.println("Invalid port: "+ port +". port number must be from 0 to 65535");
    }
}
