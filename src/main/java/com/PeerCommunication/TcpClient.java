package com.PeerCommunication;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

import com.Helper.GlobalHelper;

public class TcpClient {

    public static void connectAndHandShake(
        String ip,
        int port,
        byte[] peerId,
        byte[] infoHash
    ) {
        int connectionTimeout = 5000;
        int readTimeoutMs = 10000;
        Thread.startVirtualThread(() -> {

            try (
                Socket socket = new Socket();
            ){
                
                socket.connect(new InetSocketAddress(ip,port),connectionTimeout);
                socket.setSoTimeout(readTimeoutMs);
                socket.setTcpNoDelay(true);
                    try (
                        CommunicationHandler handler = new CommunicationHandler(socket, peerId,infoHash);
                    ) {
    
                        if (handler.initiateClientCommunication()) {
                            handler.getTorrentSession().getTransferCoordinator().getPeersManager().registerNewPeer(GlobalHelper.convertToHexString(handler.getOPeerId()), handler);
                            handler.listenForMessages();
                        }
                        
                    }
    
                
    
                
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

    }
    
}