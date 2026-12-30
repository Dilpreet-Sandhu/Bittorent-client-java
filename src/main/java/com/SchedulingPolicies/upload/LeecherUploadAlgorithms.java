package com.SchedulingPolicies.upload;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.PeerCommunication.CommunicationHandler;

public class LeecherUploadAlgorithms {

    public void rankPeers(
            List<CommunicationHandler> interestedPeers) throws IOException {

        Map<CommunicationHandler, Double> downloadSpeedMap = new HashMap<>();

        for (CommunicationHandler h : interestedPeers) {

            downloadSpeedMap.put(h, h.getDownloadSpeed());

        }

        Collections.sort(interestedPeers,(a,b) -> Double.compare(downloadSpeedMap.get(b),downloadSpeedMap.get(a)));

    }

    

}
