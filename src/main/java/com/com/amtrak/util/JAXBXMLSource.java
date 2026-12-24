/**
 *
 * 04/24/2017 BB SPR-U565 Change validation method for JAXB 2.0
 * 06/21/2017 BB  SPR-U565 Changes to support new Arrow EBS router
 * 06/27/2017 BB  SPR-U565 Remove unused obsolete imports
 */
package com.amtrak.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Collectors;
import java.util.Iterator;


import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import java.io.File;
import java.io.IOException;

import javax.xml.XMLConstants;
import javax.xml.bind.util.JAXBSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Insert the type's description here. Creation date: (3/7/2003 4:30:03 PM)
 *
 * @author:
 */
public class JAXBXMLSource extends XMLSource {

    private static final long serialVersionUID = 5396242695981578077L;

    private static final Logger logger = LogManager.getLogger(JAXBXMLSource.class);

    private static final SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
    private static final Map<String, JAXBContext> contextsByPackage = new HashMap<>();
    private static final Map<String, Schema> schemasByPackage = new HashMap<>();

    private JAXBContext jaxbContext = null;
    private final Set<String> packages = new HashSet<>();
    private String packageString = null;

    private Class xmlBeanClass;

    private Marshaller marshaller;
    private Unmarshaller unmarshaller = null;

    static {
        initializeSchemas();
    }

    private static void initializeSchemas() {
        logger.info("Initializing JAXB Contexts and XML Schemas...");
        schemasByPackage.clear();
        contextsByPackage.clear();
        try {
            schemasByPackage.put("com.amtrak.UpdateTrainStatus", schemaFactory.newSchema(new File("UpdateTrainStatusRQ.xsd")));
            contextsByPackage.put("com.amtrak.UpdateTrainStatus", JAXBContext.newInstance("com.amtrak.UpdateTrainStatus"));
            schemasByPackage.put("com.amtrak.TrainManifest", schemaFactory.newSchema(new File("TrainManifestRQ.xsd")));
            contextsByPackage.put("com.amtrak.TrainManifest", JAXBContext.newInstance("com.amtrak.TrainManifest"));
            schemasByPackage.put("com.amtrak.TrainInfov2", schemaFactory.newSchema(new File("TrainInfoRQ.xsd")));
            contextsByPackage.put("com.amtrak.TrainInfov2", JAXBContext.newInstance("com.amtrak.TrainInfov2"));
            schemasByPackage.put("com.amtrak.messages", schemaFactory.newSchema(new File("AmtrakMessages.xsd")));
            contextsByPackage.put("com.amtrak.messages", JAXBContext.newInstance("com.amtrak.messages"));
            contextsByPackage.put("com.amtrak.config", JAXBContext.newInstance("com.amtrak.config"));
            contextsByPackage.put("com.amtrak.njt2msgs", JAXBContext.newInstance("com.amtrak.njt2msgs"));
            // Any exception here is essentially fatal
        } catch (SAXException ex) {
            logger.error("Error while initializing XML validation Schemas", ex);
            System.exit(-2);
        } catch (JAXBException ex) {
            logger.error("Error while initializing JAXBContexts", ex);
            System.exit(-3);
        }
    }

    /**
     * JAXBXMLSource constructor comment.
     *
     * @param packageNames
     */
    public JAXBXMLSource(String[] packageNames) {
        super();
        addPackages(packageNames);
    }

    /**
     * JAXBXMLSource constructor comment.
     *
     * @param packageNames
     * @param xmlBytes
     * @throws javax.xml.bind.JAXBException
     */
    public JAXBXMLSource(String[] packageNames, byte[] xmlBytes) throws JAXBException {
        super();
        addPackages(packageNames);
        try {
            unmarshal(xmlBytes);
        } catch (JAXBException jbe) {
            getLogger().error("Unable to unmarshall input in constructor", jbe);
            throw jbe;
        }
    }

    /**
     * JAXBXMLSource constructor comment.
     *
     * @param packageNames
     * @param is
     * @throws javax.xml.bind.JAXBException
     */
    public JAXBXMLSource(String[] packageNames, InputStream is) throws JAXBException {
        super();
        addPackages(packageNames);
        try {
            unmarshal(is);
        } catch (JAXBException jbe) {
            getLogger().error("Unable to unmarshall input in constructor", jbe);
            throw jbe;
        }
    }

    /**
     * JAXBXMLSource constructor comment.
     *
     * @param packageNames
     * @param xmlString
     * @throws javax.xml.bind.JAXBException
     */
    public JAXBXMLSource(String[] packageNames, String xmlString) throws JAXBException {
        super();
        addPackages(packageNames);
        try {
            unmarshal(xmlString.getBytes());
        } catch (JAXBException jbe) {
            getLogger().error("Unable to unmarshall input in constructor", jbe);
            throw jbe;
        }
    }

    /**
     * Create an empty JAXBXMLSource to hold the specified class. Best use is to
     * pass the interface name - this is what will be returned on subsequent
     * calls to get the xmlBeanName.
     *
     * @param xmlBeanClass java.lang.Class
     * @throws java.lang.ClassNotFoundException
     */
    public JAXBXMLSource(Class xmlBeanClass) throws ClassNotFoundException {
        super();
        this.xmlBeanClass = xmlBeanClass;

        String interfaceName = XMLUtility.deriveJaxbInterfaceName(xmlBeanClass.getName());
        addPackages(XMLUtility.extractPackageName(interfaceName));

        try {
            setXmlBean(XMLUtility.newJAXBInstance(xmlBeanClass));
        } catch (ClassNotFoundException e) {
            getLogger().error("Unable to load class: " + xmlBeanClass.getName(), e);
            throw e;
        }
    }

    /**
     * Create an empty JAXBXMLSource to hold the specified class. Best use is to
     * pass the interface name - this is what will be returned on subsequent
     * calls to get the xmlBeanName.
     *
     * @param xmlBeanClass java.lang.Class
     * @param bytes
     * @throws java.lang.ClassNotFoundException
     * @throws javax.xml.bind.JAXBException
     */
    public JAXBXMLSource(Class xmlBeanClass, byte[] bytes) throws ClassNotFoundException, JAXBException {
        super();
        this.xmlBeanClass = xmlBeanClass;

        String interfaceName = XMLUtility.deriveJaxbInterfaceName(xmlBeanClass.getName());
        addPackages(XMLUtility.extractPackageName(interfaceName));

        try {
            setXmlBean(XMLUtility.newJAXBInstance(xmlBeanClass));
        } catch (ClassNotFoundException e) {
            getLogger().error("Unable to load class: " + xmlBeanClass.getName(), e);
            throw e;
        }

        try {
            unmarshal(bytes);
        } catch (JAXBException jbe) {
            getLogger().error("Unable to unmarshall input in constructor", jbe);
            throw jbe;
        }
    }

    /**
     * Create an empty JAXBXMLSource to hold the specified class. Best use is to
     * pass the interface name - this is what will be returned on subsequent
     * calls to get the xmlBeanName.
     *
     * @param xmlBeanClass java.lang.Class
     * @param is
     * @throws java.lang.ClassNotFoundException
     * @throws javax.xml.bind.JAXBException
     */
    public JAXBXMLSource(Class xmlBeanClass, InputStream is) throws ClassNotFoundException, JAXBException {
        super();
        this.xmlBeanClass = xmlBeanClass;

        String interfaceName = XMLUtility.deriveJaxbInterfaceName(xmlBeanClass.getName());
        addPackages(XMLUtility.extractPackageName(interfaceName));

        try {
            setXmlBean(XMLUtility.newJAXBInstance(xmlBeanClass));
        } catch (ClassNotFoundException e) {
            getLogger().error("Unable to load class: " + xmlBeanClass.getName(), e);
            throw e;
        }

        try {
            unmarshal(is);
        } catch (JAXBException jbe) {
            getLogger().error("Unable to unmarshall input in constructor", jbe);
            throw jbe;
        } catch (Throwable t) {
            getLogger().error("Unable to unmarshall input in constructor", t);
        }
    }

    /**
     * Create an empty JAXBXMLSource to hold the specified class. Best use is to
     * pass the interface name - this is what will be returned on subsequent
     * calls to get the xmlBeanName.
     *
     * @param xmlBeanClass java.lang.Class
     * @param xmlString
     * @throws java.lang.ClassNotFoundException
     * @throws javax.xml.bind.JAXBException
     */
    public JAXBXMLSource(Class xmlBeanClass, String xmlString) throws ClassNotFoundException, JAXBException {
        super();
        this.xmlBeanClass = xmlBeanClass;

        String interfaceName = XMLUtility.deriveJaxbInterfaceName(xmlBeanClass.getName());
        addPackages(XMLUtility.extractPackageName(interfaceName));

        try {
            setXmlBean(XMLUtility.newJAXBInstance(xmlBeanClass));
        } catch (ClassNotFoundException e) {
            getLogger().error("Unable to load class: " + xmlBeanClass.getName(), e);
            throw e;
        }

        try {
            unmarshal(xmlString.getBytes());
        } catch (JAXBException jbe) {
            getLogger().error("Unable to unmarshall input in constructor", jbe);
            throw jbe;
        }
    }

    /**
     * JAXBXMLSource constructor comment.
     *
     * @param xmlBean Object, packageNames String
     */
    public JAXBXMLSource(Object xmlBean) {
        super(xmlBean);
        // xmlBeanClass = xmlBean.getClass();
        getLogger().debug(() -> "Created JAXBXMLSource with xmlBean class name: " + xmlBean.getClass().getName());
        addPackages(XMLUtility.deriveJaxbInterfacePackageName(xmlBean));
    }

    /**
     * JAXBXMLSource constructor comment.
     *
     * @param packageNames
     */
    public JAXBXMLSource(String packageNames) {
        super();
        addPackages(packageNames);
    }

    /**
     * JAXBXMLSource constructor comment.
     *
     * @param packageNames
     * @param xmlBytes
     * @throws javax.xml.bind.JAXBException
     */
    public JAXBXMLSource(String packageNames, byte[] xmlBytes) throws JAXBException {
        super();
        addPackages(packageNames);
        try {
            unmarshal(xmlBytes);
        } catch (JAXBException jbe) {
            getLogger().error("Unable to unmarshall input in constructor", jbe);
            throw jbe;
        }
    }

    /**
     * JAXBXMLSource constructor comment.
     *
     * @param packageNames
     * @param is
     * @throws javax.xml.bind.JAXBException
     */
    public JAXBXMLSource(String packageNames, InputStream is) throws JAXBException {
        super();
        addPackages(packageNames);
        try {
            unmarshal(is);
        } catch (JAXBException jbe) {
            getLogger().error("Unable to unmarshall input in constructor", jbe);
            throw jbe;
        }
    }

    /**
     * JAXBXMLSource constructor comment.
     *
     * @param packageNames
     * @param xmlString
     * @throws javax.xml.bind.JAXBException
     */
    public JAXBXMLSource(String packageNames, String xmlString) throws JAXBException {
        super();
        addPackages(packageNames);
        try {
            unmarshal(xmlString.getBytes());
        } catch (JAXBException jbe) {
            getLogger().error("Unable to unmarshall input in constructor", jbe);
            throw jbe;
        }
    }

    /**
     * Add packages from an array of strings. Creation date: (3/12/2003 10:23:32
     * AM)
     *
     * @param packageNames java.lang.String[]
     */
    private void addPackages(String[] packageNames) {
        this.packages.addAll(Arrays.asList(packageNames));
        this.packageString = this.packages.stream().collect(Collectors.joining(":"));
        this.initialize();
    }

    /**
     * Add packages, colon or comma delimited. Creation date: (3/12/2003
     * 10:23:32 AM)
     *
     * @param packageNames java.lang.String
     */
    private void addPackages(String packageNames) {
        packageNames = packageNames.replace(",", ":");
        this.packages.add(packageNames);
        this.packageString = this.packages.stream().collect(Collectors.joining(":"));
        this.initialize();
    }

    private void initialize() {
        if (this.jaxbContext != null) {
            return; // Already initialized
        }
        this.jaxbContext = contextsByPackage.get(this.packageString);
        if (this.jaxbContext == null) {
            Optional<JAXBContext> ojctx = addJaxbContext(packageString);
            if (!ojctx.isPresent()) {
                System.exit(-1);  // Might as well; it's not going to work
            }
            this.jaxbContext = ojctx.get();
        }
        try {
            this.marshaller = this.jaxbContext.createMarshaller();
            this.marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            this.unmarshaller = this.jaxbContext.createUnmarshaller();
        } catch (JAXBException e) {
            getLogger().fatal(String.format("Couldn't create JAXB Marshaller/Unmarshaller for packages(s) %s",
                this.packageString), e);
            System.exit(-1);
        }
    }

    private static synchronized Optional<JAXBContext> addJaxbContext(String packageName) {
        try {
            JAXBContext jctx = JAXBContext.newInstance(packageName);
            logger.info(String.format("Adding JAXBContext for package %s", packageName));
            contextsByPackage.put(packageName, jctx);
            return Optional.of(jctx);
        } catch (JAXBException e) {
            logger.fatal(String.format("Couldn't create JAXBContext for package %s",
                packageName), e);
        }
        return Optional.empty();
    }

    /**
     * MCN - clone not used
     *
     * @return java.lang.Object
     */
    @Override
    public Object clone() {
        JAXBXMLSource newJaxb = new JAXBXMLSource(getPackageNamesArray());

        byte[] bytes = getXML();
        if (bytes != null) {
            ByteArrayInputStream in = new ByteArrayInputStream(bytes);
            try {
                newJaxb.unmarshal(in);
            } catch (JAXBException e) {
                getLogger().error("Clone unable to unmarshal: " + e.getMessage());
            }
        }

        if (xmlBeanClass != null) {
            newJaxb.xmlBeanClass = xmlBeanClass;
        }

        return newJaxb;
    }

    /**
     * Insert the method's description here. Creation date: (3/11/2003 2:29:07
     * PM)
     *
     * @return javax.xml.bind.JAXBContext
     */
    protected JAXBContext getJaxbContext() {
        return this.jaxbContext;
    }

    /**
     * Insert the method's description here. Creation date: (3/11/2003 2:57:13
     * PM)
     *
     * @return javax.xml.bind.Marshaller
     */
    protected Marshaller getMarshaller() {
        return this.marshaller;
    }

    /**
     * Insert the method's description here. Creation date: (3/11/2003 2:31:21
     * PM)
     *
     * @return java.lang.String[]
     */
    private String[] getPackageNamesArray() {
        String[] pkgs = new String[this.packages.size()];
        return this.packages.toArray(pkgs);
    }

    /**
     * Insert the method's description here. Creation date: (3/11/2003 2:57:39
     * PM)
     *
     * @return javax.xml.bind.Unmarshaller
     */
    protected javax.xml.bind.Unmarshaller getUnmarshaller() {
        return unmarshaller;
    }

    /**
     * Fills the byte array XML with the XML representation of the data.
     *
     * @return
     */
    @Override
    public byte[] getXML() {
        if (XML != null) {
            return XML;
        }

        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            marshal(bos);
            return bos.toByteArray();
        } catch (JAXBException e) {
            // Already logged
            return null;
        }
    }

    /**
     * Insert the method's description here. Creation date: (3/17/2003 3:43:11
     * PM)
     *
     * @return java.lang.Object
     */
    @Override
    public java.lang.Object getXmlBean() {
        if (xmlBean == null) {
            if (getXML() != null) {
                try {
                    unmarshal(getXML());
                } catch (JAXBException e) {
                    getLogger().error("Unmarshal exception: " + e.getMessage());
                }
            }
        }
        return xmlBean;
    }

    /**
     * Insert the method's description here. Creation date: (3/11/2003 2:42:27
     * PM)
     *
     * @param outputStream
     * @throws javax.xml.bind.JAXBException
     */
    public void marshal(OutputStream outputStream) throws JAXBException {
        Object xmlTmp = null;
        try {
            xmlTmp = getXmlBean();
            if (xmlTmp == null) {
                getLogger().error("Attempted to marshal a NULL object", new Exception());
                return;
            }
            getMarshaller().marshal(xmlTmp, outputStream);
        } catch (Exception ex) {
            String msg = String.format("A Marshal error occurred for object class %s",
                xmlTmp == null ? "NULL" : xmlTmp.getClass().getCanonicalName());
            getLogger().error(msg, ex);
            if (ex instanceof JAXBException) {
                throw ex;
            }
        }
    }

    /**
     * Insert the method's description here. Creation date: (3/11/2003 2:42:27
     * PM)
     *
     * @param xmlBytes
     * @throws javax.xml.bind.JAXBException
     */
    public final void unmarshal(byte[] xmlBytes) throws JAXBException {
        ByteArrayInputStream inputStream = new ByteArrayInputStream(xmlBytes);
        unmarshal(inputStream);
    }

    /**
     * Insert the method's description here. Creation date: (3/11/2003 2:42:27
     * PM)
     *
     * @param inputStream
     * @throws javax.xml.bind.JAXBException
     */
    public final void unmarshal(InputStream inputStream) throws JAXBException {
        reset();
        setXmlBean(getUnmarshaller().unmarshal(inputStream));
        fixCalendarProperties(getXmlBean());
    }

    /**
     * Validates the object, logging errors.
     *
     * @param o
     * @return
     */
    public boolean validateAndLog(Object o) {
        if(o == null) return false;
        String cname = o.getClass().getCanonicalName();
        getLogger().debug(() -> "Validating instance of class " + cname);

        try {
            String pkg = o.getClass().getPackage().getName();
            pkg = pkg.replace(".impl", "");  //  remove any implementation package identifiers (Java 8 JAXB)
            JAXBContext ctx = contextsByPackage.get(pkg);
            if (ctx == null) {
                Optional<JAXBContext> ojctx = addJaxbContext(pkg);
                if (!ojctx.isPresent()) {
                    logger.error(String.format("Failed to validate class %s - no JAXBContext", cname));
                    return false;
                }
                ctx = ojctx.get();
            }
            Schema schema = schemasByPackage.get(pkg);
            if (schema == null) {
                logger.error(String.format("Failed to validate class %s - no Schema", cname));
                return false;
            }

            JAXBSource source = new JAXBSource(ctx, o);
            Validator validator = schema.newValidator();
            validator.setErrorHandler(new MyErrorHandler());
            validator.validate(source);
        } catch (JAXBException | IOException | SAXException e) {
            getLogger().error(String.format("Exception thrown while validating %s", cname), e);
            return false;
        }

        return true;
    }

    /**
     * Validates the object, logging errors.
     *
     * @return
     */
    public boolean validateAndLog() {
        return validateAndLog(this.getXmlBean());
    }

    /**
     * This method uses reflections to find all properties returning a calendar
     * object and to
     * 
     * @param o
     */
    private void fixCalendarProperties(Object o) {
        if (o == null) {
            return;
        }

        Class c = o.getClass();

        // check every getter.
        Method[] methods = c.getMethods();
        for (int i = 0; i < methods.length; i++) {
            // look for a calendar getter/setter
            if (methods[i].getName().startsWith("get") &&
                    (methods[i].getParameterTypes().length == 0)) {

                Object value = null;
                getLogger().debug("Invoking " + methods[i].getName() + " to get property");
                try {
                    value = methods[i].invoke(o, new Object[0]);

                } catch (IllegalArgumentException | IllegalAccessException | InvocationTargetException e) {
                    getLogger().error("Reflection exception thrown trying to update property " +
                                    methods[i].getName(), e);
                }

                if (value != null) {
                    if (value instanceof Calendar) {
                        Calendar cal = (Calendar) value;
                        getLogger().debug(() -> "Method returned time " + cal.getTime().toString() + " before assigning timezone");
                        getLogger().debug(() -> "Timezone before assignment: " + cal.getTimeZone().getDisplayName());

                        int year = cal.get(Calendar.YEAR);
                        int month = cal.get(Calendar.MONTH);
                        int day = cal.get(Calendar.DAY_OF_MONTH);
                        int hour = cal.get(Calendar.HOUR_OF_DAY);
                        int min = cal.get(Calendar.MINUTE);
                        int sec = cal.get(Calendar.SECOND);

                        cal.setTimeZone(TimeZone.getDefault());
                        cal.set(year, month, day, hour, min, sec);

                        getLogger().debug(() -> "Time after setting timezone to default: " + cal.getTime().toString());

                    } else if (value instanceof Collection) {
                        getLogger().trace("Property is a collection");
                        Iterator iter = ((Collection) value).iterator();
                        while (iter.hasNext()) {
                            fixCalendarProperties(iter.next());
                        }
                    } else if (value.getClass().isArray()) {
                        getLogger().trace("Property is an array");
                        for (int j = 0; j < Array.getLength(value); j++) {
                            fixCalendarProperties(Array.get(value, j));
                        }
                    }
                }

            }
        }
    }

    /**
     * Error handler class for validator
     */
    public class MyErrorHandler implements ErrorHandler {

        @Override
        public void warning(SAXParseException exception) throws SAXException {
            getLogger().error("SAX Parse WARNING", exception);
        }

        @Override
        public void error(SAXParseException exception) throws SAXException {
            getLogger().error("SAX Parse ERROR", exception);
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
            getLogger().fatal("SAX Parse FATAL ERROR", exception);
        }
    }
}
