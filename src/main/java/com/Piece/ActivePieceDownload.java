package com.Piece;

import java.util.BitSet;

public class ActivePieceDownload {
   
    int index;
    byte[] data;

    BitSet downloadedBlocks;
    BitSet requestedBlocks;


    public synchronized void receiveBlock(

        int begin,
        byte[] data

    ) {

        //validate block


    }

}
