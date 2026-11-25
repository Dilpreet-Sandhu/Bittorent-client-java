package com.Piece;

public class PieceInfo {

    public static enum PieceState {
        MISSING,VERIFIED,RECEIVING
    }
    
    private PieceState state;
    private byte[] pieceHash;
    PieceInfo(int l,byte[] pieceHash) {

        state = PieceState.MISSING;
        this.pieceHash = pieceHash;

    }

    public byte[] getPieceHash() {

        return pieceHash;

    }

    public PieceState getState() {
        return state;
    }

}
