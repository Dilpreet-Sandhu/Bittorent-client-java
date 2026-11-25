package com.PeerCommunication;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.HexFormat;
import java.util.List;

import com.Helper.GlobalHelper;
import com.Piece.PieceInfo;
import com.bittorrent.App;
import com.bittorrent.TorrentSession;

public class CommunicationHandler implements AutoCloseable {

    Socket socket;
    PeerState peerState;
    DataInputStream in;
    DataOutputStream out;
    byte[] infoHash;
    byte[] peerId;
    byte[] oPeerId;
    byte[] peerBitField;

    CommunicationHandler(
        Socket socket,
        byte[] peerId,
        byte[] infoHash
    ) throws IOException{
            this.socket = socket;
            this.in = new DataInputStream(socket.getInputStream());
            this.out = new DataOutputStream(socket.getOutputStream());
            this.peerState = new PeerState();
            this.peerId = peerId;
            this.infoHash = infoHash;

            
    }

    public boolean initiateServerCommuncation() throws IOException{

        this.oPeerId = Helper.receiveHandshake(
            in,
            infoHash
        );
        
        Helper.sendHandShake(out,infoHash,peerId);

        System.out.println("connect to tcp client " + HexFormat.of().formatHex(oPeerId));
        
        return true;

    }

    public boolean initiateClientCommunication() throws IOException {

        Helper.sendHandShake(out, infoHash,peerId);

        this.oPeerId = Helper.receiveHandshake(in, infoHash);

         System.out.println("connect to tcp server " + HexFormat.of().formatHex(oPeerId));

        return true;

    }

    public void listenForMessages() throws IOException {
        while (true) {
            int length = in.readInt();

            if (length == 0) {

                System.out.println("keep alive ");
                continue;
            }

            byte messageId = in.readByte();


            switch (messageId) {
                case 1:
                    peerState.setPeerChoking(true);
                    break;
                case 2:
                    peerState.setPeerChoking(false);
                    break;
                case 3:
                    peerState.setPeerInterested(true);
                    break;
                case 4:
                    peerState.setPeerInterested(false);
                    break;
                case 5:
                    int pieceIndex = in.readInt();
                    setBitFieldIndex(pieceIndex);
                    break;
                case 6:
                    if (length - 1 > 0) {
                        in.readFully(peerBitField);
                    }
                    break;
                case 7:
                    int index = in.readInt();
                    int begin = in.readInt();
                    int blockLength = in.readInt();


                    
                default:
                    break;
            }


        }
    }

    public void setBitFieldIndex(
        int index
    ) {

        int byteIndex = index / 8;
        int bitIndex = index % 8;

        peerBitField[byteIndex] |= (byte) (1 << (7 - bitIndex));

    }

    public void handlePieceRequest(
        int index,
        int begin,
        int length
    ) throws IOException{

        if (peerState.getAmChoking()) return;

        TorrentSession s = App.sessions.get(GlobalHelper.convertToHexString(infoHash));

        byte[] bitField = s.getBitField();

        if (index >= bitField.length || index < 0) return;

        boolean have = Helper.checkIfPieceExists(bitField, index);

        if (!have) return;

        //send the piece to peer
        

    }
    public void handleRecieveBlock(
        int index,
        int begin,
        byte[] block
    ) throws IOException{

        


    }

    
    @Override 
    public void close() throws IOException {
        socket.close();
    }
    
}
