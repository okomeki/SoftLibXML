/*
 * Copyright 2026 okome.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package net.siisise.xml;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

/**
 * XML Namespace.
 * Document と類似のもの
 */
public class Namespace {

    // xmlns:
    public static final String XML_URI = "http://www.w3.org/1998/namespace";
    public static final String XMLNS_URI = "http://www.w3.org/2000/xmlns/";
    // 例
    public static final String XHTML_URI = "http://www.w3.org/1999/xhtml";
    public static final String SVG_URI = "http://www.w3.org/2000/svg";

    public static final Namespace XML_NS = new Namespace(null, "xml", XML_URI);
    public static final Namespace XMLNS_NS = new Namespace(null, "xmlns", XMLNS_URI);
    public static final Namespace DEFAULT_NS = new Namespace(null, "", "");

    Document doc;
    String prefix;
    URI uri;

    /**
     *
     * @param doc
     * @param prefix
     * @param uri
     */
    Namespace(Document doc, String prefix, URI uri) {
        this.doc = doc;
        this.prefix = prefix;
        this.uri = uri;
    }

    /**
     *
     * @param doc
     * @param prefix
     * @param uri
     */
    Namespace(Document doc, String prefix, String uri) {
        this.doc = doc;
        this.prefix = prefix;
        try {
            this.uri = new URI(uri == null ? "" : uri);
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    Namespace(Namespace ns) {
        doc = ns.doc;
        prefix = ns.prefix;
        uri = ns.uri;
    }

    public String getPrefix() {
        return prefix;
    }

    public URI getURI() {
        return uri;
    }
    
    public String getNamespaceURI() {
        return uri.toString();
    }

    public XNode toObj(Node item) {
        if (item == null) {
            return null;
        }
        short nt = item.getNodeType();

        switch (nt) {
            case Node.ELEMENT_NODE:
                return new XElement(this, (Element) item);
            case Node.TEXT_NODE:
                return new XText(this, (Text) item);
            default:
                return new XNode(this, item);
        }
    }

    /**
     * null対策
     *
     * @param xn XNode
     * @return Node
     */
    public Node toNode(XNode xn) {
        return (xn == null) ? null : xn.getNode();
    }

    /**
     * List変換.
     *
     * @param <E>
     * @param nl XML nodelist
     * @return Java XNode List
     */
    public <E extends XNode> List<E> toList(NodeList nl) {
        int len = nl.getLength();
        List<E> nll = new ArrayList<>(len);
        for (int i = 0; i < len; i++) {
            nll.add((E) toObj(nl.item(i)));
        }
        return nll;
    }

    /**
     *
     * @param tagName
     * @return
     */
    public XElement createElement(String tagName) {
        return new XElement(this, doc.createElementNS(uri.toString(), tagName));
    }

    public XText createTextNode(String text) {
        return new XText(this, doc.createTextNode(text));
    }

    public XAttribute createAttribute(String name) {
        return new XAttribute(this, doc.createAttributeNS(uri.toString(), name));
    }
}
