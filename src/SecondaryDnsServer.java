import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class SecondaryDnsServer
{
     private static final int BUFFER_SIZE = 1024;





     public static void main(String[] args) throws IOException
     {
          if (args.length != 3)
          {
               System.out.println("Usage: java SecondaryDnsServer <serverName> <port> <csvFilePath>");
               return;
          }

          String serverName = args[0];
          int port = Integer.parseInt(args[1]);
          String csvFilePath = args[2];

          Map<String, String> records = new HashMap<>();

          for (String line : Files.readAllLines(Path.of(csvFilePath)))
          {
               String cleanLine = line.trim();

               if (cleanLine.isEmpty())
               {
                    continue;
               }

               String[] parts = cleanLine.split(",");

               if (parts.length == 2)
               {
                    records.put(parts[0].trim().toLowerCase(), parts[1].trim());
               }
          }

          try (DatagramSocket socket = new DatagramSocket(port))
          {
               System.out.println(serverName + " listening on UDP port " + port);

               while (true)
               {
                    DatagramPacket requestPacket = new DatagramPacket(new byte[BUFFER_SIZE], BUFFER_SIZE);
                    socket.receive(requestPacket);

                    String request = new String(
                         requestPacket.getData(),
                         0,
                         requestPacket.getLength(),
                         StandardCharsets.UTF_8
                    ).trim();

                    String response;

                    if (!request.startsWith("QUERY "))
                    {
                         response = "ERROR Invalid request format";
                    }
                    else
                    {
                         String domain = request.substring(6).trim().toLowerCase();
                         String ipAddress = records.get(domain);

                         if (ipAddress != null)
                         {
                              System.out.println(serverName + " resolved " + domain + " -> " + ipAddress);
                              response = "OK " + ipAddress;
                         }
                         else
                         {
                              System.out.println(serverName + " does not contain " + domain);
                              response = "NOT_FOUND";
                         }
                    }

                    byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
                    DatagramPacket responsePacket = new DatagramPacket(
                         responseBytes,
                         responseBytes.length,
                         requestPacket.getAddress(),
                         requestPacket.getPort()
                    );
                    socket.send(responsePacket);
               }
          }
     }
}
