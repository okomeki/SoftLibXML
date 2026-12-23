package net.siisise.xml;

import org.w3c.dom.Text;

/**
 *
 */
public class XText extends XNode<Text> {
    
    /**
     * 
     * @param ns 
     * @param node 
     */
    public XText(Namespace ns, Text node) {
        super(ns, node);
    }

    public XText(Text node) {
        super(node);
    }
    
    
}
