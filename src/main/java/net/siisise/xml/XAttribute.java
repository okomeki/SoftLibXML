package net.siisise.xml;

import org.w3c.dom.Node;

/**
 *
 */
public class XAttribute extends XNode {

    public XAttribute(Namespace ns, Node node) {
        super(ns, node);
    }
/*
    public XAttribute(Namespace ns, String name) {
        super(ns, ns.createAttribute(name));
    }
*/
}
