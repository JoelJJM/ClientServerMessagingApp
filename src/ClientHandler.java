import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler implements Runnable {

    public static ArrayList<ClientHandler> clientsList = new ArrayList<ClientHandler>();

    private BufferedReader bufferedReader;
    private BufferedWriter bufferedWriter;
    private Socket clientSocket;
    private String clientUsername;

    public ClientHandler(Socket clientSocket) {
        try {
            this.clientSocket = clientSocket;
            this.bufferedReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()));
            this.clientUsername = bufferedReader.readLine();

            clientsList.add(this);
            broadcastMessage("SERVER: " + clientUsername + " has entered the chat!");

        } catch (IOException e) {
            closeEverything(clientSocket, bufferedReader, bufferedWriter);
        }
    }

    // Constantly listens for incoming messages and braodcasts them out to all other
    // clients
    @Override
    public void run() {
        String messageFromClient;

        while (clientSocket.isConnected()) {
            try {
                messageFromClient = this.bufferedReader.readLine();
                broadcastMessage(messageFromClient);
            } catch (IOException e) {
                closeEverything(clientSocket, bufferedReader, bufferedWriter);
                break;
            }
        }
    }

    // Sends a string of text to all clients
    public void broadcastMessage(String message) {
        for (ClientHandler client : clientsList) {
            if (!client.clientUsername.equals(clientUsername)) {
                try {
                    client.bufferedWriter.write(message);
                    client.bufferedWriter.newLine();
                    client.bufferedWriter.flush();
                } catch (IOException e) {
                    closeEverything(clientSocket, bufferedReader, bufferedWriter);
                }
            }
        }
    }

    public void removeClient() {
        clientsList.remove(this);
        broadcastMessage("SERVER:" + clientUsername + " has left the chat!");
    }

    public void closeEverything(Socket socket, BufferedReader bufferedReader, BufferedWriter bufferedWriter) {
        removeClient();
        try {
            if (bufferedReader != null) {
                bufferedReader.close();
            }
            if (bufferedWriter != null) {
                bufferedWriter.close();
            }
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
