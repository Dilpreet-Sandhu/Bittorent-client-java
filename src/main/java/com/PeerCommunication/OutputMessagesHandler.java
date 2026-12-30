package com.PeerCommunication;

import java.io.DataOutputStream;
import java.io.IOException;

public class OutputMessagesHandler {

    DataOutputStream out;
    Object writeLock = new Object();

    public OutputMessagesHandler(DataOutputStream out) {
        this.out = out;
    }

    public void sendKeepAliveMessage(
        
    ) throws IOException {

        synchronized (writeLock) {
            out.writeInt(0);
            out.flush();
        }


    }

    public  void sendChokeMessge(
        
    ) throws IOException {

        synchronized (writeLock) {

            out.writeInt(1);
    
            out.writeByte(0);
    
            out.flush();
        }


    }
    
    public  void sendUnChokeMessage(
        
    ) throws IOException {

        synchronized (writeLock) {

            out.writeInt(1);
    
            out.writeByte(1);
    
            out.flush();
        }


    }

    public  void sendInterestedMessage(
        
    ) throws IOException {

        synchronized (writeLock) {

            out.writeInt(1);
    
            out.writeByte(2);
    
            out.flush();
        }


    }

    public  void sendNotInterestedMessage(
        
    ) throws IOException {

        synchronized (writeLock) {

            out.writeInt(1);
    
            out.writeByte(3);
    
            out.flush();
        }


    }
    
    public  void sendHaveMessage(
        
        int index
    ) throws IOException{

        synchronized (writeLock) {

            out.writeInt(5);
    
            out.writeByte(4);
    
            out.writeInt(index);
    
            out.flush();
        }


    }

    public  void sendBitFieldMessage(
        
        byte[] bitField
    ) throws IOException {

        synchronized (writeLock) {
            out.writeInt(1 + bitField.length);
    
            out.writeByte(5);
    
            out.write(bitField);
    
            out.flush();
        }


    }

    public  void requestPieceMessage(
        
        int index,
        int offset,
        int length
    ) throws IOException{

        synchronized (writeLock) {
            out.writeInt(13);
    
            out.writeByte(6);
    
            out.writeInt(index);
            out.writeInt(offset);
            out.writeInt(length);
    
            out.flush();
        }


    }

    public  void pieceMessage(
        
        int index,
        int begin,
        byte[] data
    ) throws IOException {

        synchronized (writeLock) {
            out.writeInt(9 + data.length);
    
            out.writeByte(7);
    
            out.writeInt(index);
    
            out.writeInt(begin);
    
            out.write(data);
    
            out.flush();
        }


    }

     public  void cancelMessage(
        
        int index,
        int offset,
        int length
    ) throws IOException{

        synchronized (writeLock) {
            out.writeInt(13);
    
            out.writeByte(8);
    
            out.writeInt(index);
            out.writeInt(offset);
            out.writeInt(length);
    
            out.flush();
        }


    }
    
}
