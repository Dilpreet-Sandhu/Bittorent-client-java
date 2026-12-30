package com.CentralAuthority;

import java.util.concurrent.ConcurrentHashMap;

import com.PeerCommunication.CommunicationHandler;

public class PeerManagement {

    private ConcurrentHashMap<String,CommunicationHandler> peerMap = new ConcurrentHashMap<>();
    private int MAX_PEERS;

    public PeerManagement(
        int maxPeers
    ) {

        this.MAX_PEERS = maxPeers;


    }

    public void registerNewPeer(
        String peerId,
        CommunicationHandler handler
    ) {
        if (peerMap.size() == MAX_PEERS) return;

        peerMap.putIfAbsent(peerId, handler);

    }

    public void removePeer(String peerId) {
        peerMap.remove(peerId);
    }

    public CommunicationHandler getPeer(String peerId) {
        return peerMap.get(peerId);
    }

    public int getSize() {
        return peerMap.size();
    }

     

    public void checkPeerMapInvariance() {
        if (peerMap.size() > MAX_PEERS) throw new Error("maximum number of peers exceeded");
    }
    
}
