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
        // NOTE: Don't forget to run unescapeXMLChars on the SSMLText
        if(ssml == null) throw new IllegalArgumentException("ssml is null") ; 
        Parser p = new Parser(ssml) ; 
        p.skipWhitespace() ; 
        SSMLNode node = p. parseNode() ; 
        p.skipWhitespace() ; 

        if(!p.eof()) throw new IllegalArgumentException("Trailing content after valid SSML") ;
        
        return node; 
        // throw new UnsupportedOperationException("Implement this function");
    }

    // Recursively converts SSML node to string and unescapes XML chars
    public static String ssmlNodeToText(SSMLNode node) {
        if(node == null) return "" ; 
        if(node instanceof SSMLText t ){
            return unescapeXMLChars(t.text()) ; 
        }
        else if (node instanceof SSMLElement elem){
            StringBuilder sb = new StringBuilder();
            for(SSMLNode child : elem.children()){
                sb.append(ssmlNodeToText(child)) ; 
            }
            return sb.toString();
        }
        // throw new UnsupportedOperationException("Implement this function");
        return "" ; 
    }

    // Already done for you
    public static String unescapeXMLChars(String text) {
        if(text ==null) return null ; 
        return text.replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
    }

    public sealed interface SSMLNode permits SSMLElement, SSMLText {}

    public record SSMLElement(String name, List<SSMLAttribute> attributes, List<SSMLNode> children) implements SSMLNode {
        public SSMLElement{
            if(name==null || name.isEmpty()) throw new IllegalArgumentException("elem name ") ; 
            attributes = attributes == null ? List.of() : List.copyOf(attributes) ; 
            children =  children == null ? List.of() : List.copyOf(children) ;
        }

    }

    public record SSMLAttribute(String name, String value) {
         public SSMLAttribute{
            if(name==null || name.isEmpty()) throw new IllegalArgumentException("attrib name ") ; 
            value=value==null?"":value ; 
         }
    }

    public record SSMLText(String text) implements SSMLNode {
         public SSMLText{
            text=text==null?"":text;
         }
    }


     private static final class Parser{
        private final String s ; 
        private int i ; 

        Parser(String s){
            this.s = s ; 
            this.i=0;
        }

        boolean eof(){
            return i>=s.length() ; 
        }

        char ch(){
            return s.charAt(i) ; 
        }

        void skipWhitespace(){
            while (!eof()) {
                    char c = ch() ; 
                    if(c==' ' || c=='\n' || c=='\r' || c== '\t') i++ ; 
                    else break ; 
            }
        }

        SSMLNode parseNode(){
            if(eof()) throw new IllegalArgumentException("unexpected eof") ; 
            if(ch()=='<') return parseElement() ; 
            else return new SSMLText(parseText()) ; 
        }

        String parseText(){
            int start = i ;
            while(!eof() && ch()!='<') i++ ; 
            return s.substring(start,i) ; 
        }


        SSMLElement parseElement(){
            except('<') ; 
            String name = parseName() ; 
            skipWhitespace();
            List<SSMLAttribute> attribs = new ArrayList<>() ; 

            while(!eof() && ch()!='>' && ch()!='/'){
                attribs.add(parseAttribute()) ; 
                skipWhitespace();
            }

            if(eof()) throw new IllegalArgumentException("Unterminated start tag") ;


            if(ch()=='/') {
                i++;
                except('>') ; 
                return new SSMLElement(name, attribs,List.of()) ; 
            }
            except('>') ; 


            List<SSMLNode> kids = new ArrayList<>(); 
            while (true){
                if(eof()) throw new IllegalArgumentException("Missing end tag for" + name) ; 
                if(s.startsWith("</" , i )){
                    i+=2;
                    String endName = parseName() ; 
                    skipWhitespace();
                    except('>') ; 

                    if(!name.equals(endName)){
                        throw new IllegalArgumentException("Mismatched end tag") ; 
                    }
break ; 
                }

                if(ch()=='<') kids.add(parseElement()) ; 
            }
            return new SSMLElement(name, attribs, kids) ; 
        }

        SSMLAttribute parseAttribute(){
            skipWhitespace();
            String name = parseName() ; 
            skipWhitespace();
            except('=') ; 
            skipWhitespace();
            String val = parseQuoted() ; 
            return new SSMLAttribute(name, val) ; 
        }

        String parseName() {
            if(eof()) throw new IllegalArgumentException("We Expect name ") ; 
            int start = i ; 
            char c  = ch() ; 

            if(!isNameStart(c)) throw new IllegalArgumentException("Invalid name") ; 
            i++; 

            while(!eof() && isNamePart(ch())) i++;
            return s.substring(start,i)  ;
        }

        boolean isNameStart(char c ){
            return Character.isLetter(c) || c=='_' || c ==':' ; 
        }

        boolean isNamePart(char c){
            return Character.isLetterOrDigit(c) || c=='_' || c ==':' || c=='.' || c =='-';
        }

        String parseQuoted(){
            if(eof()) throw new IllegalArgumentException("We Expect quoated value ") ;
            char q = ch() ; 
            
            // if(q!='\" && q!='"') thro
            i++;
            int start = i ; 
            while(!eof() && ch() !=q) i++ ; 
            if(eof()) throw new IllegalArgumentException("We Expect quoated value ") ;

            String v = s.substring(start,i) ; 
            i++;
            return v ; 
   
        }

        void except(char expected){
            if(eof() || ch()!= expected){
                throw new IllegalArgumentException("Expected" + expected) ; 
            }
            i++ ; 
        }



    }

}
