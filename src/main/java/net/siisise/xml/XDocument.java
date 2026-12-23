/*
 * Copyright 2025 okome.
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
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * XML Document の軽いwrap.
 * Element とその前のをリストで保存する.
 */
public class XDocument extends XNode<Document> {

    List<XNode> nodes = new ArrayList<>();

    XElement root;

    /**
     * 
     * @param doc 
     */
    public XDocument(Document doc) {
        super(new Namespace(doc, doc.getPrefix(), doc.getNamespaceURI()), doc);
        root = new XElement(ns, val.getDocumentElement());
    }

    public XElement getDocumentElement() {
        return root;
    }

    /**
     * 仮XNode変換.
     *
     * @param item Node
     * @return
     */
    @Override
    public XNode toObj(Node item) {
        if (item == null) {
            return null;
        }

        XNode xp = null;
        Node p = item.getParentNode();
        if (p != null) {
            xp = toObj(p);
        }

        // ツリー
        Namespace n;

        String nsURI = item.getNamespaceURI();
        if (nsURI != null) {
            String pre = item.getPrefix();
            try {
                n = new Namespace(doc, pre, new URI(nsURI)); //root.toObj(item);
            } catch (URISyntaxException ex) {
                // URI Exception
                throw new java.lang.IllegalStateException();
            }
//            m = new XNode(n, item);
            return n.toObj(item);
        }

        return ns.toObj(item);
    }

    /**
     * List変換.
     *
     * @param <E>
     * @param nl XML nodelist
     * @return Java XNode List
     */
    @Override
    public <E extends XNode> List<E> toList(NodeList nl) {
        int len = nl.getLength();
        List<E> nll = new ArrayList<>(len);
        for (int i = 0; i < len; i++) {
            nll.add((E) toObj(nl.item(i)));
        }
        return nll;
    }

    /**
     * root 要素に namespace 定義を追加する. XElement 単位で作成できるといい.
     *
     * @param prefix prefix
     * @param uri uri
     * @return namespace 仮
     */
    public Namespace createNamespace(String prefix, URI uri) {
        return root.createNamespace(prefix, uri);
    }

    public Namespace createNamespace(String prefix, String uri) throws URISyntaxException {
        return createNamespace(prefix, new URI(uri));
    }

    /**
     *
     * @param prefix
     * @return
     */
    public String getNamespaceURI(String prefix) {
        Namespace ns = getNamespaceFromPrefix(prefix);
        if (ns == null) {
            throw new IllegalArgumentException();
        }
        return ns.getNamespaceURI();
    }

    public String getPrefix(String namespaceURI) {
        Namespace ns = getNamespaceFromURI(namespaceURI);
        if (ns == null) {
            throw new IllegalArgumentException();
        }
        return ns.getPrefix();
    }

    /**
     * root要素のnamespaceを取得する.
     *
     * @param prefix
     * @return
     */
    public Namespace getNamespaceFromPrefix(String prefix) {
        return root.getNamespaceFromPrefix(prefix);
    }

    public Namespace getNamespaceFromURI(String namespaceURI) {
        return root.getNamespaceFromURI(namespaceURI);
    }

    /**
     * Namespace
     *
     * @param tagName
     * @return
     */
    @Override
    public XElement createElement(String tagName) {
        return ns.createElement(tagName);
    }

    /**
     * Text node 作成.
     *  
     * @param text テキスト
     * @return 
     */
    @Override
    public XText createTextNode(String text) {
        return ns.createTextNode(text);
    }

    /**
     * 
     * @param name
     * @return 
     */
    @Override
    public XAttribute createAttribute(String name) {
        return ns.createAttribute(name);
    }

    /**
     *
     * @param data
     * @return
     */
    public XComment createComment(String data) {
        return new XComment(doc.createComment(data));
    }
}
