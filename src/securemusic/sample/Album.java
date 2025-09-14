/*
 * Copyright 2008 Sun Microsystems, Inc. All rights reserved
 *
 * Use is subject to license terms.
 */
package securemusic.sample;

import com.sun.mep.client.api.BusinessObject;
import com.synchronica.commons.date.DateStringParser;
import com.synchronica.commons.date.Iso8601Converter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * A music album object (adapted from Santiago's MusicAlbum business object)
 * 
 * @author Santiago.PericasGeertsen@sun.com
 * @author ryan.shoemaker@sun.com
 */
public class Album extends BusinessObject {

    private static final String DEFAULT_VALUE = "$$default$$";

    String albumName;
    /**
     * Album's artist.
     */
    String artist;
    /**
     * Date in which the album was published.
     */
    Date datePublished;
    /**
     * Album's rating from 1 to 5.
     */
    int rating;

    public Album() {
        super();
    }
    
    public Album(String name) {
        super(name);
    }
    
    public String getArtist() {
        return artist;
    }

    public Date getDatePublished() {
        return datePublished;
    }

//    public String getAlbumName() {
//        return albumName;
//    }

    public int getRating() {
        return rating;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public void setDatePublished(Date datePublished) {
        this.datePublished = datePublished;
    }

//    public void setAlbumName(String name) {
//        this.albumName = name;
//    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getExtension() {
        return ".alb";
    }

    public byte[] serialize() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DataOutputStream dOut = new DataOutputStream(out);

        dOut.writeUTF(getName());
        dOut.writeUTF(artist != null ? artist : DEFAULT_VALUE);
        dOut.writeUTF(datePublished != null ? getSimplifiedDate(datePublished) : DEFAULT_VALUE);
        dOut.writeUTF(Integer.toString(rating));
        dOut.flush();
        
        System.err.println("Serializing album:");
        System.err.println("    Name: "  + getName());
        System.err.println("  Artist: "  + artist != null ? artist : DEFAULT_VALUE);
        System.err.println("    Date: "  + datePublished != null ? getSimplifiedDate(datePublished) : DEFAULT_VALUE);
        System.err.println("  Rating: "  + Integer.toString(rating));
        
        return out.toByteArray();
    }

    public void deserialize(byte[] array) throws IOException {
        ByteArrayInputStream in = new ByteArrayInputStream(array);
        DataInputStream dIn = new DataInputStream(in);

        albumName = dIn.readUTF();
        artist = dIn.readUTF();
        if (artist.equals(DEFAULT_VALUE)) {
            artist = null;
        }
        
        DateStringParser dateParser = new Iso8601Converter();
        String date = dIn.readUTF();
        Calendar c = dateParser.stringToCalendar(date, TimeZone.getDefault());
        datePublished = date.equals(DEFAULT_VALUE) ? null : c.getTime();
        
        rating = Integer.parseInt(dIn.readUTF());
    }
    
    public static String getSimplifiedDate(Date d) {
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        StringBuffer str = new StringBuffer();
        str.append(c.get(Calendar.YEAR));
        int month = c.get(Calendar.MONTH) + 1;
        int day = c.get(Calendar.DAY_OF_MONTH);
        if (month < 10) {
            str.append("0" + month);
        } else {
            str.append(month);
        }
        if (day < 10) {
            str.append("0" + day);
        } else {
            str.append(day);
        }
        return str.toString();
    }

}
