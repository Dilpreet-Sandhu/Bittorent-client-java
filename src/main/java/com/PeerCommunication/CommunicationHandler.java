package com.PeerCommunication;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.HexFormat;
import java.util.function.Consumer;
import java.util.function.Function;

import com.Helper.GlobalHelper;
import com.Helper.RateManager;
import com.Piece.ActivePieceDownload;
import com.bittorrent.App;
import com.bittorrent.TorrentSession;

public class CommunicationHandler implements AutoCloseable {

    Socket socket;
    private State peerState;
    private final DataInputStream in;
    private final DataOutputStream out;
    byte[] infoHash;
    byte[] peerId;
    byte[] oPeerId;
    byte[] peerBitField;
    private TorrentSession session;
    private final RateManager downloadRateManager;
    private final RateManager uploadRateManager;
    private final OutputMessagesHandler messageHandler;

    CommunicationHandler(
        Socket socket,
        byte[] peerId,
        byte[] infoHash
    ) throws IOException{
            this.socket = socket;
            this.in = new DataInputStream(socket.getInputStream());
            this.out = new DataOutputStream(socket.getOutputStream());
            this.peerState = new State();
            this.peerId = peerId;
            this.infoHash = infoHash;
            session = App.sessions.get(GlobalHelper.convertToHexString(infoHash));
            if (session == null) throw new RuntimeException("no active session for the given torrent file");
            this.downloadRateManager = new RateManager(20, System.nanoTime());
            this.uploadRateManager = new RateManager(20,System.nanoTime());
            this.messageHandler = new OutputMessagesHandler(out);
            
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
                case 0:
                    peerState.setPeerChoking(true);
                    break;
                case 1:
                    peerState.setPeerChoking(false);
                    break;
                case 2:
                    peerState.setPeerInterested(true);
                    break;
                case 3:
                    peerState.setPeerInterested(false);
                    break;
                case 4:
                    int pieceIndex = in.readInt();
                    setBitFieldIndex(pieceIndex);
                    break;
                case 5:
                    if (length - 1 > 0) {
                        in.readFully(peerBitField);
                    }
                    break;
                case 6:
                    int index = in.readInt();
                    int begin = in.readInt();
                    int blockLength = in.readInt();
                    handleBlockRequest(index, begin, blockLength);
                    break;
                case 7:
                    int bIndex = in.readInt();
                    int bBegin = in.readInt();
                    byte[] data = new byte[length - 9];
                    if (length - 9 > 0) {
                        in.readFully(data);
                    }
                    handleRecieveBlock(
                        bIndex,
                        bBegin,
                        data
                    );
                    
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

    public void handleBlockRequest(
        int index,
        int begin,
        int length
    ) throws IOException{

        if (peerState.getAmChoking()) return;

        byte[] bitField = session.getBitField();

        if (index >= bitField.length || index < 0) return;

        boolean have = Helper.checkIfPieceExists(bitField, index);

        if (!have) return;


        //TODO update upload rate metric
        //TODO send the piece to peer
        

    }
    public void handleRecieveBlock(
        int index,
        int begin,
        byte[] block
    ) throws IOException{


        ActivePieceDownload activePiece = session.getActivePiecesMap().get(index);

        //it means that i am not recieving blocks 
        // from this piece
        if (activePiece == null) return;

        //for the download speed metric
        downloadRateManager.write(block.length);

        activePiece.receiveBlock(begin,block);

    }


    public TorrentSession getTorrentSession() {
        return session;
    }
    public byte[] getOPeerId() {
        return oPeerId;
    }
    public RateManager getDownloadRateManager() {
        return downloadRateManager;
    }
    public State getState() {
        return peerState;
    }
    public double getDownloadSpeed() {
        return downloadRateManager.getSpeed();
    }
    public double getUploadSpeed() {
        return uploadRateManager.getSpeed();
    }


    public  void unchokePeer() throws IOException{

       if (!peerState.getPeerInterested()) return;

        messageHandler.sendUnChokeMessage();

        peerState.setAmChoking(false);


    }

    public  void chokePeer() throws IOException {

        messageHandler.sendChokeMessge();

        peerState.setAmChoking(true);

    }


    

    
    @Override 
    public void close() throws IOException {
        socket.close();
    }
    
}
