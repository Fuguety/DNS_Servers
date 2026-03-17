import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

public class MainServer
{
     private static final int MAIN_SERVER_PORT = 5000;
     private static final int BUFFER_SIZE = 1024;
     private static final int SERVER_TIMEOUT_MS = 2000;
     private static final String HOST = "127.0.0.1";





     public void start() throws IOException
     {
          String[] serverNames = { "S2", "S3", "S4" };
          int[] serverPorts = { 5001, 5002, 5003 };

          try (DatagramSocket socket = new DatagramSocket(MAIN_SERVER_PORT))
          {
               System.out.println("S1 listening on UDP port " + MAIN_SERVER_PORT);

               while (true)
               {
                    DatagramPacket clientPacket = new DatagramPacket(new byte[BUFFER_SIZE], BUFFER_SIZE);
                    socket.receive(clientPacket);

                    String request = new String(
                         clientPacket.getData(),
                         0,
                         clientPacket.getLength(),
                         StandardCharsets.UTF_8
                    ).trim();
                    System.out.println("S1 received: " + request);
                    String response = "NOT_FOUND";

                    if (!request.startsWith("QUERY "))
                    {
                         response = "ERROR Invalid request format";
                    }
                    else
                    {
                         String domain = request.substring(6).trim().toLowerCase();

                         for (int i = 0; i < serverNames.length; i++)
                         {
                              String query = "QUERY " + domain;
                              byte[] queryBytes = query.getBytes(StandardCharsets.UTF_8);

                              try (DatagramSocket secondarySocket = new DatagramSocket())
                              {
                                   secondarySocket.setSoTimeout(SERVER_TIMEOUT_MS);

                                   DatagramPacket requestPacket = new DatagramPacket(
                                        queryBytes,
                                        queryBytes.length,
                                        InetAddress.getByName(HOST),
                                        serverPorts[i]
                                   );
                                   secondarySocket.send(requestPacket);

                                   DatagramPacket responsePacketFromServer = new DatagramPacket(new byte[BUFFER_SIZE], BUFFER_SIZE);
                                   secondarySocket.receive(responsePacketFromServer);

                                   String secondaryResponse = new String(
                                        responsePacketFromServer.getData(),
                                        0,
                                        responsePacketFromServer.getLength(),
                                        StandardCharsets.UTF_8
                                   ).trim();

                                   System.out.println("S1 received from " + serverNames[i] + ": " + secondaryResponse);

                                   if (secondaryResponse.startsWith("OK "))
                                   {
                                        response = secondaryResponse;
                                        break;
                                   }
                              }
                              catch (SocketTimeoutException exception)
                              {
                                   System.out.println("S1 timeout waiting for " + serverNames[i]);
                              }
                         }
                    }

                    byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
                    DatagramPacket responsePacket = new DatagramPacket(
                         responseBytes,
                         responseBytes.length,
                         clientPacket.getAddress(),
                         clientPacket.getPort()
                    );
                    socket.send(responsePacket);
               }
          }
     }





     public static void main(String[] args) throws IOException
     {
          MainServer server = new MainServer();
          server.start();
     }
}
