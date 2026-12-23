package net.siisise.xml;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;

/**
 * List,Mapを使ったElement
 */
public class XElement extends XNode<Element> {

    /**
     * ElementNS ElementにNSがある場合はそちらを優先するかもしれない
     *
     * @param ns
     * @param e
     */
    public XElement(Namespace ns, Element e) {
        super(ns, e);
    }

    public XElement(Namespace ns, String name) {
        this(ns, ns.doc.createElementNS(ns.getURI().toString(), name));
    }

    public XElement(Element e) {
        super(e);
    }

    public String getTagName() {
        return val.getTagName();
    }

    /**
     *
     * @return
     */
    @Override
    public XElement getParent() {
        //val.getParentNode();
        return (XElement) parent;
    }

    /**
     * attribute 設定.
     *
     * @param name attribute名
     * @param value attribute値
     * @throws DOMException
     */
    public void setAttribute(String name, String value) throws DOMException {
        if (ns != null) {
            val.setAttributeNS(ns.getURI().toString(), name, value);
        }
        val.setAttribute(name, value);
    }

    /**
     * namespace付きattribute 設定.
     *
     * @param ns namespace
     * @param name attribute名
     * @param value attribute値
     */
    public void setAttribute(Namespace ns, String name, String value) {
        val.setAttributeNS(ns.getURI().toString(), name, value);
    }

    public void removeAttribute(String name) throws DOMException {
        val.removeAttribute(name);
    }

    public void removeAttribute(Namespace ns, String name) throws DOMException {
        val.removeAttributeNS(ns.getURI().toString(), name);
    }

    /**
     * getAttribute そのまま.
     *
     * @param name attribute prefix
     * @return attribute
     */
    public String getAttribute(String name) {
        return val.getAttribute(name);
    }

    /**
     * attributeのget
     *
     * @param ns namespace
     * @param name attribute prefix
     * @return attrubute
     */
    public String getAttribute(String ns, String name) {
        return val.getAttributeNS(ns, name);
    }

    public boolean hasAttributes() {
        return val.hasAttributes();
    }

    public boolean hasAttribute(String name) {
        return val.hasAttribute(name);
    }

    public boolean hasAttribute(String ns, String name) {
        return val.hasAttributeNS(ns, ns);
    }

    /**
     * 階層構造を飛び越える (HTMLに最適、XMLには不適?)
     *
     * @param tagName
     * @return
     */
    public List<XElement> getElementsByTagName(String tagName) {
        return toList(val.getElementsByTagName(tagName));
    }

//    public List<XElement> getElementsByTagName(String ns, String tag) {
//        return toList(val.getElementsByTagNameNS(ns, tag));
//    }
    public List<XElement> getElements() {
        return elementStream().collect(Collectors.toList());
    }

    Stream<XElement> elementStream() {
        List<XNode> nodes = getChildNodes();
        return nodes.parallelStream().filter(e -> e instanceof XElement).map(e -> (XElement) e);
    }

    public List<XElement> getElements(String tag) {
        return elementStream().filter(e -> e.getTagName().equals(tag))
                .collect(Collectors.toList());
    }

    public List<XElement> getElements(String ns, String tag) {
        return elementStream()
                .filter(e -> e.equals(ns, tag))
                .collect(Collectors.toList());
    }

    /**
     * 仮 Namespace取得.
     *
     * @return Namespace一覧
     */
    public List<Namespace> getNamespaces() {
        Map<String, String> attrs = this.getAttributes();
        String xmlNs = attrs.get("xmlns");

        List<Namespace> list;
        list = attrs.entrySet().stream().filter(e -> e.getKey().startsWith("xmlns:")).map(e
                -> {
            String n = e.getKey().substring(6);
            return new Namespace(doc, n, e.getValue());
        }).collect(Collectors.toList());
        list = new ArrayList(list);
        if (xmlNs != null) {
            list.add(0, new Namespace(doc, "", xmlNs));
        }
        return list;
    }

    /**
     * Namespace の作成.
     *
     * @param prefix
     * @param uri
     * @return
     */
    public Namespace createNamespace(String prefix, URI uri) {
        Namespace namespace = new Namespace(doc, prefix, uri);
        setAttribute(Namespace.XMLNS_NS, namespace.getPrefix(), namespace.getNamespaceURI());
        //nsMap.put(prefix, namespace);
        //uriNsMap.put(uri.toString(), namespace);
        return namespace;
    }

    /**
     * getFirstElement かもしれない
     *
     * @param name
     * @return
     */
    public XElement getTag(String name) {
        return elementStream().filter(e -> e.getTagName().equals(name)).findFirst().orElse(null);
    }

    /**
     * Documentでnamespaceが有効になっていること
     *
     * @param ns prefix space
     * @param name
     * @return
     */
    public XElement getTag(String ns, String name) {
        return elementStream().filter(e -> e.equals(ns, name)).findFirst().orElse(null);
    }

    /**
     * 名前の一致だけ確認する.
     *
     * @param ns prefix space
     * @param name
     * @return
     */
    boolean equals(String ns, String name) {
        return getNamespaceURI().equals(ns) && getLocalName().equals(name);
    }

    public void removeElements(String tag) {
        List<XElement> eles = getElements(tag);
        for (XElement ele : eles) {
            remove(ele);
        }
    }

    Map<String, Namespace> nsURIMap = new HashMap<>();
    Map<String, Namespace> nsPrefixMap = new HashMap<>();

    /**
     * 仮.
     *
     * @param prefix
     * @return
     */
    public Namespace getNamespaceFromPrefix(String prefix) {
        Namespace n = nsPrefixMap.get(prefix);
        if (n == null) {
            // Node 側検索
            String nm = val.getNodeName();
            System.out.println("xml:element:" + nm);
            // XNode側検索
            XElement p = getParent();
            if (p != null) {
                n = p.getNamespaceFromPrefix(prefix);
            }
        }
        return n;
    }

    public Namespace getNamespaceFromURI(String uri) {
        Namespace n = nsURIMap.get(uri);
        if (n == null) {
            XElement p = getParent();
            if (p != null) {
                return p.getNamespaceFromURI(uri);
            }
        }
        return n;
    }
}
