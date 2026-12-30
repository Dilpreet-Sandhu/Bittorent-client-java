package com.Piece;

import java.util.BitSet;

public class ActivePieceDownload {
   
    int index;
    byte[] data;
    static final int BLOCK_SIZE = 16384;
    BitSet downloadedBlocks;
    BitSet requestedBlocks;
    int noOfBlocks;

    ActivePieceDownload(
        int length
    ) {

        data = new byte[length];

        this.noOfBlocks = (int) Math.ceil(length / BLOCK_SIZE);

        downloadedBlocks = new BitSet(noOfBlocks);
        requestedBlocks = new BitSet(noOfBlocks);

    }


    public synchronized boolean receiveBlock(
        int begin,
        byte[] block
    ) {

        //validate block
        if (begin < 0 || begin >= data.length) return false;


        if (begin % BLOCK_SIZE != 0) return false;

        int expectedLength = Math.min(BLOCK_SIZE, data.length - begin);

        if (block == null || block.length != expectedLength) return false;

        int blockIndex = begin / BLOCK_SIZE;
        if (downloadedBlocks.get(blockIndex)) return false;

        System.arraycopy(block, 0, data, begin, block.length);
        
        downloadedBlocks.set(blockIndex);
        requestedBlocks.clear(blockIndex);

        return true;
       
    }


    public int getIndex() {
        return index;
    }
    public byte[] getData() {
        return data;
    }
    public BitSet getDownlodedBlocks() {
        return downloadedBlocks;
    }
    public BitSet getRequestedBlocks() {
        return requestedBlocks;
    }
    
}
