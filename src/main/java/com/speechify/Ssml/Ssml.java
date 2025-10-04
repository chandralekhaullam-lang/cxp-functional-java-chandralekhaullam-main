package com.speechify.Ssml;

import java.util.*;

/**
 * SSML (Speech Synthesis Markup Language) is a subset of XML specifically
 * designed for controlling synthesis. You can see examples of how the SSML
 * should be parsed in com.speechify.SSMLTest in `src/test/java/SSMLTest.java`.
 *
 * You may:
 *  - Read online guides to supplement information given in com.speechify.SSMLTest to understand SSML syntax.
 * You must not:
 *  - Use XML parsing libraries or the DocumentBuilderFactory. The task should be solved only using string manipulation.
 *  - Read guides about how to code an XML or SSML parser.
 */
public class Ssml {

    // Parses SSML to a SSMLNode, throwing on invalid SSML
    public static SSMLNode parseSSML(String ssml) {
        if(ssml == null || ssml.isEmpty()){
            throw new IllegalArgumentException("Tags could not be parsed");

        }
        return parseElement(ssml.trim());
    }
    private static SSMLNode parseElement(String ssml){
        int openTagS = ssml.indexOf('<');
        int openTagE = ssml.indexOf('>',openTagS);
        if(openTagS == -1 ||  openTagE == -1){
              throw new IllegalArgumentException("Tags could not be parsed");
        }
        String tagName = ssml.substring(openTagS+1, openTagE).trim();
        if(tagName.endsWith("/")){
            tagName = tagName.substring(0, tagName.length()-1).trim();
            return new SSMLElement(tagName, Collections.emptyList(), Collections.emptyList());
        }
        String closeTag = "</" + tagName + ">";
        int closeTagStart  = ssml.indexOf(closeTag);
        if(closeTagStart == -1)   throw new IllegalArgumentException("Tags could not be parsed");
        String inner = ssml.substring(openTagE + 1 , closeTagStart).trim();
        List<SSMLNode> children = new ArrayList<>();
        while (inner.contains("<")){
            int childStart = inner.indexOf('<');
            if(childStart > 0 ){
                String textPart = inner.substring(0, childStart).trim();
                if(!textPart.isEmpty()){
                    children.add(new SSMLText(unescapeXMLChars(textPart)));
                }
            }
            int childEnd = inner.indexOf('>', childStart);
            String childTag =  inner.substring(childStart, childEnd + 1);
            String childName = childTag.replace("<", "").replace(">", "").replace("/", "").trim();
            int childClose = inner.indexOf("</" + childName + ">", childEnd);
            if(childClose == -1){
                int selfClose = inner.indexOf("/>", childStart);
                if(selfClose != -1){
                    String singleTag = inner.substring(childStart, selfClose + 2);
                    children.add(parseElement(singleTag));
                    inner = inner.substring(selfClose + 2).trim();
                    continue;
                }
     throw new IllegalArgumentException("Tags could not be parsed");
            }
            String childBlock = inner.substring(childStart, childClose + childName.length() + 3);
            children.add(parseElement(childBlock));
            inner = inner.substring(childClose + childName.length() + 3).trim();
        }
        if(!inner.isEmpty() && !inner.startsWith("<")){
            children.add(new SSMLText(unescapeXMLChars(inner)));
        }
        return new SSMLElement(tagName, Collections.emptyList(), children);

    }

    public static String ssmlNodeToText(SSMLNode node) {
       if(node == null) return "";
       StringBuilder sb =  new StringBuilder();
       if(node instanceof SSMLText textNode){
          sb.append(unescapeXMLChars(textNode.text()));
       } else if (node instanceof SSMLElement elementNode){
          for(SSMLNode child: elementNode.children()){
             sb.append(ssmlNodeToText(child));
          }
       }
       return sb.toString();
    } 

    // Already done for you
    public static String unescapeXMLChars(String text) {
        return text.replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
    }

    public sealed interface SSMLNode permits SSMLElement, SSMLText {}

    public record SSMLElement(String name, List<SSMLAttribute> attributes, List<SSMLNode> children) implements SSMLNode {}

    public record SSMLAttribute(String name, String value) {}

    public record SSMLText(String text) implements SSMLNode {}
}
