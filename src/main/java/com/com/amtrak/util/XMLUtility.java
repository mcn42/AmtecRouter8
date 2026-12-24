/**
 *
 * 04/24/2017 BB SPR-U565 Changes for JAXB 2.0 and Java 1.8
 * 01/11/2022 BB  UN-2495 update to log4j2
 */
package com.amtrak.util;

import java.lang.reflect.*;
import org.apache.logging.log4j.*;
import java.io.*;
import java.util.*;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.parsers.*;

/**
 * Class bringing together several XML utilities to parse and unparse XML
 * documents into DOM's.
 *
 * @author: 
 */
public class XMLUtility {
	private static javax.xml.parsers.DocumentBuilder documentBuilder = null;
	private static HashMap packageFactories = new HashMap();
	protected static transient Logger logger = LogManager.getLogger(XMLUtility.class.getName());

	public static class PackageInterface {
		private String packageName;
		private String interfaceName;

		public PackageInterface (Class c) {
		    Package pkg = c.getPackage();
		    packageName = pkg.getName();
		    interfaceName = c.getName().substring(packageName.length()+1);
		    
		}

		public String getPackageName() {
			return packageName;
		}

		public String getInterfaceName() {
			return interfaceName;
		}
	}	

	private static class FactoryMethod {
		private Object factory;
		private Method[] methods;

		protected FactoryMethod (Object aFactory, Method[] someMethods) {
			factory = aFactory;
			methods = someMethods;
		}

		protected Object invokeCreateMethod (String interfaceName) throws InvocationTargetException, IllegalAccessException {
			// expecting the short interface name (without the package)
			String createMethodName = "create" + interfaceName;
			createMethodName = createMethodName.replaceAll("\\$", "");
			for (int i=0; i<methods.length; i++) {
				if (methods[i].getName().equals(createMethodName)) {
					try {
						return methods[i].invoke(factory, (Object[])null);
					} catch (IllegalArgumentException e) {
						logger.error(
								"Illegal argument exception when invoking method " + 
								methods[i].getName(), e);
					} catch (IllegalAccessException e) {
						logger.error(
								"Illegal access exception when invoking method " +
								methods[i].getName(), e);
					} catch (InvocationTargetException e) {
						logger.error(
								"Invocation target exception when invoking method " +
								methods[i].getName(), e);
					}
				}
			}
			return null;
		}

		
	}
	public final static transient int JAXB_PROVIDER_SUN = 0;
    private static JAXBContext jaxbContext = null;
    private static Marshaller marshaller = null;
/**
 * XMLUtility constructor comment.
 */
private XMLUtility() {
	super();
}
/**
 * Creates an empty document.
 * @return org.w3c.dom.Document - the empty DOM.
 */
public static Document createDocument() {
	Document document=null;
	try {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		document = db.newDocument();
	}
	catch (Exception e) {
		logger.fatal("Unable to create new DOM Document", e);
		document = null;
	}

	return document;
}
/**
 * Derive implementing class name for a given JAXB interface.
 * If the passed string ends with "Impl" it is assumed
 * to be the implementing class name.
 * Creation date: (3/13/2003 1:20:21 PM)
 * @return java.lang.String
 */
public static String deriveJaxbImplementingClassName(String interfaceName) {

	if (interfaceName.endsWith("Impl")) {
		// its already an implementing class
		return interfaceName;
	}

	StringBuffer sb = new StringBuffer();

	// find the index of the last dot
	int lastDot = -1;
	int dot = interfaceName.indexOf(".", 0);
	while (dot > -1) {
		lastDot = dot;
		dot = interfaceName.indexOf(".", dot + 1);
	}

	if (lastDot < 0) return null;

	sb.append(interfaceName.substring(0,lastDot));
	
	// add impl.
	sb.append(".impl.");
	
	sb.append(interfaceName.substring(lastDot+1));
	
	// add trailing Impl to class name
	sb.append("Impl");
	
	return sb.toString();
}
/**
 * Derive JAXB interface name for a given implementing class.
 * If the passed name does not end with "Impl" it is
 * assumed to be the interface name.
 * Creation date: (3/13/2003 1:20:21 PM)
 * @return java.lang.String
 */
public static String deriveJaxbInterfaceName(String implementingClassName) {

	if (!implementingClassName.endsWith("Impl")) {
		// not an implementing class, return the passed string
		return implementingClassName;
	}

	StringBuffer sb = new StringBuffer();

	// find the index of the second to the last dot
	int lastDot = -1;
	int secondToLastDot = -1;
	int dot = implementingClassName.indexOf(".", 0);
	while (dot > -1) {
		if (lastDot > -1) {
			secondToLastDot = lastDot;
			lastDot = dot;
		}
		else {
			lastDot = dot;
		}
		dot = implementingClassName.indexOf(".", dot + 1);
	}
	
	// remove .impl
	int idx1 = implementingClassName.indexOf(".impl.", secondToLastDot);
	if (idx1 < 1) return null;

	sb.append(implementingClassName.substring(0, idx1+1));  // include the first dot
	
	// remove the trailing Impl
	int idx2 = implementingClassName.indexOf("Impl",implementingClassName.length()-4);
	if (idx2 < 0) return null;
	sb.append(implementingClassName.substring(idx1+6, idx2));
	
	return sb.toString();
}
/**
 * Insert the method's description here.
 * Creation date: (3/12/2003 11:26:17 AM)
 * @return java.lang.String
 * @param obj java.lang.Object
 */
public static String deriveJaxbInterfacePackageName(Class xmlBeanClass) {
	StringTokenizer st = new StringTokenizer(xmlBeanClass.getName(),".");
	StringBuffer sb = new StringBuffer();
	boolean first = true;
	while (st.hasMoreTokens()) {
		String s = st.nextToken();
		if (!s.equals("impl")) {
			if (st.hasMoreTokens()) {
				if (first) {
					first = false;
				}
				else {
					sb.append(".");
				}
				sb.append(s);
			}
		}

	}
	return sb.toString();
}
/**
 * Insert the method's description here.
 * Creation date: (3/12/2003 11:26:17 AM)
 * @return java.lang.String
 * @param obj java.lang.Object
 */
public static String deriveJaxbInterfacePackageName(Object obj) {
	return deriveJaxbInterfacePackageName(obj.getClass());
}
/**
 * Insert the method's description here.
 * Creation date: (3/6/2003 4:44:56 PM)
 */
public void documentToString() {}
/**
 * Converts an xml document object model (Document) back to XML.  Returns a byte array containing
 * the XML.
 *
 * @param doc org.w3c.dom.Document - the document to be converted back to XML.
 * @return byte[] - the converted document
 */
public static byte[] documentToXML(Document doc) {
	ByteArrayOutputStream boas = new ByteArrayOutputStream(1000);
	documentToXML(doc, boas);
	return boas.toByteArray();
}
/**
 * Converts an xml document object model (Document) back to XML.
 *
 * @param doc org.w3c.dom.Document - the document to be converted back to XML.
 * @param file java.io.FIle - the file to receive the xml document.
 */
public static void documentToXML(Document doc, File file) throws IOException  {

	FileOutputStream stream = new FileOutputStream(file);
	documentToXML(doc, stream);
	stream.close();	
}
/**
 * Converts an xml document object model (Document) back to XML.
 *
 * @param doc org.w3c.dom.Document - the document to be converted back to XML.
 * @param s java.io.OutputStream - the stream to receive the xml document.
 */
public static void documentToXML(Document doc, OutputStream s) {

	PrintWriter printWriter = new PrintWriter(s);
	print(doc, printWriter);
	
	printWriter.flush();
	
	
}
/**
 * Insert the method's description here.
 * Creation date: (3/17/2003 10:55:53 AM)
 * @return java.lang.String
 * @param className java.lang.Class
 */
public static String extractPackageName(Class aClass) {

	return extractPackageName(aClass.getName());
}
/**
 * Insert the method's description here.
 * Creation date: (3/17/2003 10:55:53 AM)
 * @return java.lang.String
 * @param className java.lang.Class
 */
public static String extractPackageName(String className) {

	// find the index of the last dot
	int lastDot = -1;
	int dot = className.indexOf(".", 0);
	while (dot > -1) {
		lastDot = dot;
		dot = className.indexOf(".", dot + 1);
	}

	if (lastDot < 0) return null;

	return (className.substring(0,lastDot));
}
/**
 * Gets the assoicated document builder
 * @return javax.xml.parsers.DocumentBuilder
 */
private static javax.xml.parsers.DocumentBuilder getDocumentBuilder() {
	if (documentBuilder==null) {
		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			documentBuilder = factory.newDocumentBuilder();
		}
		catch (ParserConfigurationException pce) {
			logger.fatal("Unable to instanctiate an XML parser due to a ParserConfigurationException", pce);
		}

	}

	return documentBuilder;
}
/**
 * Insert the method's description here.
 * Creation date: (3/14/2003 6:00:44 PM)
 * @return java.lang.Object
 * @param c java.lang.Class
 */
public static Object newJAXBInstance(Class jaxbInterface) throws ClassNotFoundException {

	PackageInterface pi = new PackageInterface(jaxbInterface);
	FactoryMethod fm = (FactoryMethod) packageFactories.get(pi.getPackageName());

	try {
		if (fm == null) {
			// load the factory for the package 
			Class factoryClass = Class.forName(pi.getPackageName() + ".ObjectFactory");
			Object factory = factoryClass.newInstance();
			Method[] methods = factoryClass.getDeclaredMethods();
			fm = new FactoryMethod(factory, methods);
			packageFactories.put(pi.getPackageName(), fm);
		}
		
		Object newInstance = fm.invokeCreateMethod(pi.getInterfaceName());
		return newInstance;
	}
	catch (InstantiationException e) {
		throw new ClassNotFoundException ("Instantiation exception: " + e.getMessage());
	}
	catch (InvocationTargetException e) {
		throw new ClassNotFoundException ("Unable to create class: " + e.getMessage());
	}
	catch (IllegalAccessException e) {
		throw new ClassNotFoundException ("Illegal access exception: " + e.getMessage());
	}
}
//
// Normalize the passed string, inserting escape characters were
// required.
//
// Adapted from com.ibm.xml.xpk4j.DOMWriter.normalize()
//
// @param s - the string to be normalized
// @return String - the normalized version.
private static String normalize(String s) {
    StringBuffer str = new StringBuffer();

    int len = (s != null) ? s.length() : 0;
    for (int i = 0; i < len; i++) {
        char ch = s.charAt(i);
        switch (ch) {
            case '<' :
                {
                    str.append("&lt;");
                    break;
                }
            case '>' :
                {
                    str.append("&gt;");
                    break;
                }
            case '&' :
                {
                    str.append("&amp;");
                    break;
                }
            case '"' :
                {
                    str.append("&quot;");
                    break;
                }
            default :
                {
                    str.append(ch);
                }
        }
    }

    return str.toString();

} // normalize(String):String
/** 
* Prints the specified node, recursively.
*
* Adapted from com.ibm.xml.pkx4j.DOMWriter.print()
*
*/
private static void print(Node node, PrintWriter out) {

    // is there anything to do?
    if (node == null) {
        return;
    }

    int type = node.getNodeType();
    switch (type) {
        // print document
        case Node.DOCUMENT_NODE :
            {
                // if (!canonical) {
                //out.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
                // }
                print(((Document) node).getDocumentElement(), out);
                out.flush();
                break;
            }

            // print element with attributes
        case Node.ELEMENT_NODE :
            {
                out.print('<');
                out.print(node.getNodeName());
                Attr attrs[] = sortAttributes(node.getAttributes());
                for (int i = 0; i < attrs.length; i++) {
                    Attr attr = attrs[i];
                    out.print(' ');
                    out.print(attr.getNodeName());
                    out.print("=\"");
                    out.print(normalize(attr.getNodeValue()));
                    out.print('"');
                }
                out.print('>');
                NodeList children = node.getChildNodes();
                if (children != null) {
                    int len = children.getLength();
                    for (int i = 0; i < len; i++) {
                        print(children.item(i), out);
                    }
                }
                break;
            }

            // handle entity reference nodes
        case Node.ENTITY_REFERENCE_NODE :
            {
                out.print('&');
                out.print(node.getNodeName());
                out.print(';');
                break;
            }

            // print text
        case Node.CDATA_SECTION_NODE :
        case Node.TEXT_NODE :
            {
                out.print(normalize(node.getNodeValue()));
                break;
            }

            // print processing instruction
        case Node.PROCESSING_INSTRUCTION_NODE :
            {
                out.print("<?");
                out.print(node.getNodeName());
                String data = node.getNodeValue();
                if (data != null && data.length() > 0) {
                    out.print(' ');
                    out.print(data);
                }
                out.print("?>");
                break;
            }
    }

    if (type == Node.ELEMENT_NODE) {
        out.print("</");
        out.print(node.getNodeName());
        out.print('>');
        out.flush();
    }

} // print(Node)
/**
 * Insert the method's description here.
 * Creation date: (11/26/2001 4:57:04 PM)
 * @param newDocumentBuilder javax.xml.parsers.DocumentBuilder
 */
private static void setDocumentBuilder(javax.xml.parsers.DocumentBuilder newDocumentBuilder) {
	documentBuilder = newDocumentBuilder;
}
/**
 * Sets the JAXB Provider to that specified.
 * @param provider int
 */
public static void setJAXBProvider(int provider) {

	switch (provider) {
		case JAXB_PROVIDER_SUN:
			System.setProperty("javax.xml.bind.context.factory", 
				               "com.sun.xml.bind.v2.ContextFactory");
			break;

		default:
			System.setProperty("javax.xml.bind.context.factory", 
				               "com.sun.xml.bind.v2.ContextFactory");
			break;
	}			
	
}
/**
 * Sets the JAXB Provider to that specified.
 * @param provider int
 */
public static void setJAXBProviderSun() {

	setJAXBProvider(JAXB_PROVIDER_SUN);
	
}
/** 
* Returns a sorted list of attributes.
*
* Adapted from com.ibm.xml.pkx4j.DOMWriter.sortAttributes()
*/
private static Attr[] sortAttributes(NamedNodeMap attrs) {

    int len = (attrs != null) ? attrs.getLength() : 0;
    Attr array[] = new Attr[len];
    for (int i = 0; i < len; i++) {
        array[i] = (Attr) attrs.item(i);
    }
    for (int i = 0; i < len - 1; i++) {
        String name = array[i].getNodeName();
        int index = i;
        for (int j = i + 1; j < len; j++) {
            String curName = array[j].getNodeName();
            if (curName.compareTo(name) < 0) {
                name = curName;
                index = j;
            }
        }
        if (index != i) {
            Attr temp = array[i];
            array[i] = array[index];
            array[index] = temp;
        }
    }

    return array;

} // sortAttributes(NamedNodeMap):Attr[]
/**
 * Converts the passed byte array to a document.
 *
 * @return org.w3c.dom.Document - the parsed document
 * @param source java.lang.String - the text to be parsed.
 */
public static Document XMLtoDocument(byte[] source) {

	ByteArrayInputStream bais = new ByteArrayInputStream(source);
	return XMLtoDocument(bais);
}
/**
 * Converts the passed File to a document.
 *
 * @return org.w3c.dom.Document - the parsed document
 * @param source java.lang.String - the text to be parsed.
 */
public static Document XMLtoDocument(File file) {

	try {
		return getDocumentBuilder().parse(file);
	}
	catch (IOException ioe) {
		logger.error("Unable to parse XML document due to IOException: " + ioe.getMessage(), ioe);
	}
	catch (SAXException saxe) {
		logger.error("Unable to parse XML document due to parsing error: " + saxe.getMessage(), saxe);
	}
		
	return null;
}
/**
 * Converts the passed input stream to a document.
 *
 * @return org.w3c.dom.Document - the parsed document
 * @param source java.lang.String - the text to be parsed.
 */
public static Document XMLtoDocument(InputStream is) {

	try {
		return getDocumentBuilder().parse(is);
	}
	catch (IOException ioe) {
		logger.error("Unable to parse XML document due to IOException: " + ioe.getMessage(), ioe);
	}
	catch (SAXException saxe) {
		logger.error("Unable to parse XML document due to parsing error: " + saxe.getMessage(), saxe);
	}
		
	return null;
}

/**
 * Gets a marshaller for marsalling JAXB beans.
 * @return javax.xml.bind.Marshaller
 */
public static  javax.xml.bind.Marshaller getMarshaller(Class c) throws JAXBException {
	
    
	if (jaxbContext == null) {
//		jaxbContext = com.sun.xml.bind.ContextFactory.createContext(extractPackageName(c), c.getClassLoader());
		jaxbContext = JAXBContext.newInstance(c);
	}

	if (marshaller == null) {
		marshaller = jaxbContext.createMarshaller();
	    marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
	}
	return marshaller;
}
}
