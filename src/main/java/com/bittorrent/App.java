package com.bittorrent;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

import com.PeerCommunication.TcpClient;
import com.PeerCommunication.TcpServer;


public class App {

    public static Map<String,TorrentSession> sessions = new HashMap<>();
    public static void main(String[] args) throws Exception {

        // Scanner sc = new Scanner(System.in);

        // while (true) {

        //     String s = sc.nextLine();

        //     if (s.equals("exit"))
        //         break;

        //     try {

        //         Path p = Path.of(s);

        //         byte[] bytes = Files.readAllBytes(p);

        //         Bittorrent.downloadFile(bytes);

        //     } catch (InvalidPathException e) {
        //         System.out.println("path is not valid");
        //     } catch (Exception e) {

        //         System.out.println(e.toString());

        //     }

        // }

        // sc.close(); 

        Scanner sc = new Scanner(System.in);

        byte[] infoHash = new byte[20];
        byte[] peerId = new byte[20];
        int port = Integer.parseInt(args[0]);
        int oPort = Integer.parseInt(args[1]);

        ThreadLocalRandom.current().nextBytes(peerId);


        Thread serverThread = new Thread(() -> {
            try {
                TcpServer.setUpSocketServer(infoHash, peerId,port);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        serverThread.start();


        TcpClient.connectAndHandShake(
            "127.0.0.1",
            oPort,
            peerId,
            infoHash
        );

        sc.close();


    }

    
    
       

    
}
