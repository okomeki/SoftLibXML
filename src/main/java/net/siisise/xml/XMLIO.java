package net.siisise.xml;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

/**
 * FileIOから分離する
 */
public class XMLIO {
    
//    DocumentBuilder db;
    
    private static DocumentBuilder documentBuilder() throws ParserConfigurationException {
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        dbFactory.setNamespaceAware(true);
        return dbFactory.newDocumentBuilder();
    }

    public static Document readXML(File file) throws SAXException, IOException, ParserConfigurationException {
        DocumentBuilder db = documentBuilder();
        return db.parse(file);
    }
    
    public static Document readXML(InputStream in) throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilder db = documentBuilder();
        return db.parse(in);
    }

    /**
     * 
     * @param uri
     * @return XML Document
     * @throws javax.xml.parsers.ParserConfigurationException
     * @throws org.xml.sax.SAXException
     * @throws java.io.IOException
     */
    public static Document readXML(URI uri) throws ParserConfigurationException, SAXException, IOException {
//        URLConnection con = uri.toURL().openConnection();
//        con.setRequestProperty("Accept", "*/*");
//        InputStream in = (InputStream)con.getContent();
//        byte[] data = FileIO.binRead(in);
//        System.out.println(new String(data,"utf-8"));
//        PacketA pac = new PacketA();
//        pac.write(data);
        
        //Document doc = (Document) con.getContent(new Class[] { Document.class });
//        Document doc = readXML(new java.io.ByteArrayInputStream(data));
//        in.close();
//        System.out.println(new String(data,"utf-8"));
//        return doc;
        DocumentBuilder db = documentBuilder();
        return db.parse(uri.toString());
    }

    public static Document readXML(URL url) throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilder db = documentBuilder();
        return db.parse(url.toString());
    }

    /**
     * 
     * @param doc
     * @param file
     * @throws javax.xml.transform.TransformerException
     */
    public void writeXML(Document doc, File file) throws TransformerException {
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(file);
        TrXML.transform(source, result);
    }

    public void writeXML(Document doc, File file, String encode) throws FileNotFoundException, TransformerException {
        Transformer tr = TrXML.newTransformer();
        if ( encode != null ) {
            tr.setParameter(OutputKeys.ENCODING, encode);
        }
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(file);
        tr.transform(source, result);
    }
}
