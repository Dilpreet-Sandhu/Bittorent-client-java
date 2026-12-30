package com.CentralAuthority;

import com.config.Constants;

public class TransferCoordinator {

    private PeerManagement peersManager;

    public TransferCoordinator() {

        peersManager = new PeerManagement(Constants.MAX_CONNECTIONS);

    }

    public PeerManagement getPeersManager() {
        return peersManager;
    }

}