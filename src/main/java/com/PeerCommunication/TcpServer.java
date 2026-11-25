package com.PeerCommunication;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;


public class TcpServer {


    public static void setUpSocketServer(
        byte[] infoHash,
        byte[] peerId,
        int port
    ) throws IOException {
        int readTimeoutMs = 10000;
        try (
            ServerSocket sc = new ServerSocket(port);
        ) {
            
           while (true) {

                Socket socket = sc.accept();
                socket.setSoTimeout(readTimeoutMs);
                Thread.startVirtualThread(() -> {
                    try (
                        CommunicationHandler handler = new CommunicationHandler(socket, peerId,infoHash)
                    ) {

                        if (handler.initiateServerCommuncation()) {
                            handler.listenForMessages();
                        };
                        
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });

           } 

        } catch (Exception e) {
            System.out.println("error while setting up server socket " + e.toString());
        }

    }
    
}
