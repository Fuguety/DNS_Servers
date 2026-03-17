import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

public class Client
{
     private static final String HOST = "127.0.0.1";
     private static final int MAIN_SERVER_PORT = 5000;
     private static final int BUFFER_SIZE = 1024;
     private static final int CLIENT_TIMEOUT_MS = 4000;

     public static void main(String[] args) throws IOException
     {
          if (args.length != 1)
          {
               System.out.println("Usage: java Client <domain>");
               return;
          }

          String domain = args[0].trim().toLowerCase();
          String request = "QUERY " + domain;

          try (DatagramSocket socket = new DatagramSocket())
          {
               socket.setSoTimeout(CLIENT_TIMEOUT_MS);

               byte[] requestBytes = request.getBytes(StandardCharsets.UTF_8);
               DatagramPacket requestPacket = new DatagramPacket(
                    requestBytes,
                    requestBytes.length,
                    InetAddress.getByName(HOST),
                    MAIN_SERVER_PORT
               );
               socket.send(requestPacket);

               DatagramPacket responsePacket = new DatagramPacket(new byte[BUFFER_SIZE], BUFFER_SIZE);
               socket.receive(responsePacket);
               String response = new String(
                    responsePacket.getData(),
                    0,
                    responsePacket.getLength(),
                    StandardCharsets.UTF_8
               ).trim();

               if (response.startsWith("OK "))
               {
                    System.out.println("Domain: " + domain);
                    System.out.println("IP address: " + response.substring(3).trim());
               }
               else if ("NOT_FOUND".equals(response))
               {
                    System.out.println("Error: domain was not found.");
               }
               else
               {
                    System.out.println("Error: " + response);
               }
          }
          catch (SocketTimeoutException exception)
          {
               System.out.println("Error: main server did not respond.");
          }
     }
}
