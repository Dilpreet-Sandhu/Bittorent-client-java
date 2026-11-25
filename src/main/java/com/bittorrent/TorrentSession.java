package com.bittorrent;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import com.bencode.Parser;
import com.metadata.TorrentMetaData;
import com.tracker.TrackerHandler;
import com.Piece.ActivePieceDownload;
import com.Piece.PieceInfo;
public class TorrentSession {

     byte[] rawInfoBytes;
     byte[] peerId = new byte[20];
     byte[] infoHash;
     TorrentMetaData metaData;
     byte[] bitField;
     List<PieceInfo> pieceList;
     ConcurrentHashMap<Integer,ActivePieceDownload> activePieces;

    TorrentSession(
        byte[] input
    ) throws Exception {

        Object res = Parser.parse(input,new int[] {0},this);

        this.metaData = TorrentMetaData.decodeMetaData(res);

        MessageDigest digest = MessageDigest.getInstance("SHA-1");

        this.infoHash = digest.digest(rawInfoBytes);

        ThreadLocalRandom.current().nextBytes(peerId);

    }

    public  void downloadFile(byte[] input) throws Exception{
         
            String trackerUrl = new String(new String(metaData.getAnnounce(),StandardCharsets.UTF_8));
            // String trackerUrl = "http://127.0.0.1:6969/announce";

            TrackerHandler.handleTracker(
                trackerUrl,
                infoHash,
                peerId,
                6881,
                0,
                0,
                metaData.getInfo().getLength(),
                "started"
            );

            
    

    }
    public void setRawInfoBytes(byte[] input) {
        rawInfoBytes = input;
    }
    public byte[] getPeerId() {
        return peerId;
    } 
    public byte[] getInfoHash() {
        return infoHash;
    }
    public TorrentMetaData getMetaData() {
        return metaData;
    }
    public byte[] getBitField() {
        return bitField;
    }
    public List<PieceInfo> getPieceList() {
        return pieceList;
    }
}
