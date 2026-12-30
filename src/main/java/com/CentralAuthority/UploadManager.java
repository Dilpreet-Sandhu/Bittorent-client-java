package com.CentralAuthority;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import com.PeerCommunication.CommunicationHandler;
import com.SchedulingPolicies.upload.LeecherUploadAlgorithms;
import com.SchedulingPolicies.upload.UploadPoliciesEnum;

public class UploadManager {

    UploadPoliciesEnum policy;
    private CommunicationHandler optimisticPeer;
    LeecherUploadAlgorithms leecherAlgos = new LeecherUploadAlgorithms();

    UploadManager(
            UploadPoliciesEnum policy) {
        this.policy = policy;
    }

    public void chokingAlgorithm(
            List<CommunicationHandler> interestedPeers) throws IOException {
        if (policy == UploadPoliciesEnum.LEECHER) {
            leecherAlgos.rankPeers(interestedPeers);
        } else {

            // TODO fill peers set with seeder ranking algorithm

        }

        for (int i = 3; i < interestedPeers.size(); i++) {

            if (optimisticPeer == interestedPeers.get(i))
                continue;

            if (!interestedPeers.get(i).getState().getAmChoking())
                interestedPeers.get(i).chokePeer();

        }

        for (int i = 0; i < Math.min(3, interestedPeers.size()); i++) {

            if (optimisticPeer == interestedPeers.get(i)) {

                optimisticPeer = null;
                continue;
            }

            if (interestedPeers.get(i).getState().getAmChoking()) {
                interestedPeers.get(i).unchokePeer();
            }

        }

    }

    public void optimisticUnchoke(
            List<CommunicationHandler> interestedPeers) throws IOException {

        if (interestedPeers.size() <= 3) return;


        List<CommunicationHandler> peers = interestedPeers.stream()
                                            .filter(a -> a.getState().getAmChoking())
                                            .toList();

        if (peers.size() == 0) return;

        int randomIndex = ThreadLocalRandom.current().nextInt(0,peers.size());
        
        if (optimisticPeer != null) {

            optimisticPeer.chokePeer();
            optimisticPeer = null;

        }

        peers.get(randomIndex).unchokePeer();
        optimisticPeer = peers.get(randomIndex);
        
        
    }

    public void setOptimisticPeer(CommunicationHandler peer) {
        this.optimisticPeer = peer;
    }
    public CommunicationHandler getOptimisticPeer() {
        return optimisticPeer;
    }

}
