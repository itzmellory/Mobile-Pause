package mobilepause.shot;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
public class PngStream{
    private final DataOutputStream out;
    private final Deflater deflater = new Deflater(2);
    private final DeflaterOutputStream deflate;
    public PngStream(OutputStream stream, int width, int height) throws IOException{
        out = new DataOutputStream(new BufferedOutputStream(stream, 65536));
        out.write(new byte[]{(byte)137, 80, 78, 71, 13, 10, 26, 10});
        ByteArrayOutputStream header = new ByteArrayOutputStream(13);
        DataOutputStream data = new DataOutputStream(header);
        data.writeInt(width);
        data.writeInt(height);
        data.write(8);
        data.write(2);
        data.write(0);
        data.write(0);
        data.write(0);
        chunk("IHDR", header.toByteArray(), 0, 13);
        deflate = new DeflaterOutputStream(new IdatStream(), deflater, 65536);
    }
    public void write(byte[] data, int length) throws IOException{
        deflate.write(data, 0, length);
    }
    public void finish() throws IOException{
        deflate.finish();
        deflater.end();
        chunk("IEND", new byte[0], 0, 0);
        out.flush();
        out.close();
    }
    public void abort(){
        try{
            deflater.end();
            out.close();
        }catch(Throwable ignored){
        }
    }
    private void chunk(String type, byte[] data, int offset, int length) throws IOException{
        byte[] name = new byte[]{(byte)type.charAt(0), (byte)type.charAt(1), (byte)type.charAt(2), (byte)type.charAt(3)};
        out.writeInt(length);
        out.write(name);
        out.write(data, offset, length);
        CRC32 crc = new CRC32();
        crc.update(name, 0, 4);
        crc.update(data, offset, length);
        out.writeInt((int)crc.getValue());
    }
    private class IdatStream extends OutputStream{
        @Override
        public void write(int value) throws IOException{
            chunk("IDAT", new byte[]{(byte)value}, 0, 1);
        }
        @Override
        public void write(byte[] data, int offset, int length) throws IOException{
            if(length > 0){
                chunk("IDAT", data, offset, length);
            }
        }
    }
}
