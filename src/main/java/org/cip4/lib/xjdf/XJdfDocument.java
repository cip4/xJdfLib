package org.cip4.lib.xjdf;

import org.apache.commons.lang3.StringUtils;
import org.cip4.lib.xjdf.exception.XJdfDocumentException;
import org.cip4.lib.xjdf.exception.XJdfParseException;
import org.cip4.lib.xjdf.exception.XJdfValidationException;
import org.cip4.lib.xjdf.schema.*;
import org.cip4.lib.xjdf.type.DateTime;
import org.cip4.lib.xjdf.type.IntegerList;
import org.cip4.lib.xjdf.util.Headers;
import org.cip4.lib.xjdf.util.Partitions;
import org.cip4.lib.xjdf.xml.XJdfParser;
import org.cip4.lib.xjdf.xml.XJdfValidator;
import org.jetbrains.annotations.NotNull;

import jakarta.xml.bind.JAXBElement;

import javax.xml.namespace.QName;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Create, read and modify XJDF documents.
 *
 * <p>
 * An XJDF document describes a single transaction between two applications. This class wraps the generated
 * {@link org.cip4.lib.xjdf.schema.XJDF} root element and adds convenience methods for the tasks that are repeated for
 * almost every document: setting the job ID and types, adding resource sets, adding specific resources and
 * serializing with validation.
 * </p>
 *
 * <p>
 * Before the first document is created, {@link org.cip4.lib.xjdf.XJdfConstants} must be initialized, because the
 * audit pool is generated from those values.
 * </p>
 *
 * <pre>{@code
 * XJdfDocument document = new XJdfDocument("42", "Interpreting", "Rendering");
 * ResourceSet previews = document.addResourceSet(Preview.class, ResourceSet.Usage.INPUT);
 * document.addSpecificResource(previews, new Preview()
 *     .withPreviewFileType(Preview.PreviewFileType.PNG)
 *     .withFileSpec(new FileSpec().withURL(new URI("preview.png"))));
 * byte[] xml = document.toXml();
 * }</pre>
 *
 * <p>
 * Instances are not thread-safe. Create one document per thread, or synchronize access.
 * </p>
 */
public class XJdfDocument {

    private final XJdfParser<XJDF> xjdfParser;

    private final XJdfValidator xJdfValidator;

    private final XJDF xjdf;

    /**
     * Default constructor. <br>
     * Creates an empty XJDF Document.
     */
    public XJdfDocument() {
        this(new XJDF());
    }

    /**
     * Custom Constructor. <br>
     * Accepting the required attributes of an XJDF Document for initializing.
     *
     * @param jobId The documents JobID.
     * @param types The documents types.
     */
    public XJdfDocument(String jobId, String... types) {
        this(new XJDF()
                .withJobID(jobId)
                .withTypes(types)
        );
    }

    /**
     * Creates a document by parsing the given XML.
     *
     * @param bytes The XJDF document as byte array.
     *
     * @throws XJdfParseException in case the XML cannot be parsed.
     */
    public XJdfDocument(byte[] bytes) throws XJdfParseException {
        this(new XJdfParser<XJDF>().readXml(bytes));
    }

    /**
     * Custom Constructor. <br>
     * Accepting an XJDF root node for initializing.
     *
     * @param xjdf The XJDF root node.
     */
    public XJdfDocument(XJDF xjdf) {

        // set instance variables
        this.xjdf = xjdf;
        this.xjdfParser = new XJdfParser<>();
        this.xJdfValidator = new XJdfValidator();

        // set preferred values (if not yet set)
        if (xjdf.getVersion() == null) {
            xjdf.setVersion(XJdfConstants.XJDF_CURRENT_VERSION);
        }

        // create audit created (if not yet created)
        if (xjdf.getAuditPool() == null) {
            updateAuditCreated();
        }
    }

    /**
     * Sets the documents descriptive name.
     *
     * @param descriptiveName The human-readable job description.
     */
    public void setDescriptiveName(String descriptiveName) {
        getXJdf().setDescriptiveName(descriptiveName);
    }

    /**
     * Getter of the descriptive name.
     *
     * @return Returns the human-readable job description.
     */
    public String getDescriptiveName() {
        return getXJdf().getDescriptiveName();
    }


    /**
     * Sets the documents related job id.
     *
     * @param relatedJobID The documents  related job id.
     */
    public void setRelatedJobID(String relatedJobID) {
        getXJdf().setRelatedJobID(relatedJobID);
    }

    /**
     * Getter of the related job id.
     *
     * @return The related job id.
     */
    public String getRelatedJobID() {
        return getXJdf().getRelatedJobID();
    }

    /**
     * Sets the documents job id.
     *
     * @param jobID The document's job id.
     */
    public void setJobID(String jobID) {
        getXJdf().setJobID(jobID);
    }

    /**
     * Getter of the job id.
     *
     * @return The job id.
     */
    public String getJobID() {
        return getXJdf().getJobID();
    }

    /**
     * Returns the XJDF Documents XJDF root node.
     *
     * @return The XJDF root node.
     */
    public XJDF getXJdf() {
        return xjdf;
    }

    /**
     * Returns the current XJDF Document as XML byte array.
     *
     * @return The XJDF Document as XML byte array.
     *
     * @throws XJdfParseException in case the document cannot be serialized.
     * @throws XJdfValidationException in case the document is invalid.
     */
    public byte[] toXml() throws XJdfParseException, XJdfValidationException {
        return toXml(true);
    }

    /**
     * Returns the current XJDF Document as XML byte array.
     *
     * @param validate 'false' in case validation should be skipped.
     * @return The XJDF Document as XML byte array.
     *
     * @throws XJdfParseException in case the document cannot be serialized.
     * @throws XJdfValidationException in case the document is invalid and validation is enabled.
     */
    public byte[] toXml(boolean validate) throws XJdfParseException, XJdfValidationException {

        // write xml
        final byte[] xml = xjdfParser.writeXml(this.xjdf);

        // validate
        if (validate) {
            xJdfValidator.validate(xml);
        }

        // return result
        return xml;
    }

    /**
     * Returns the document as an XML string without validation.
     *
     * @return The XML representation, or an error text if serialization fails.
     */
    @Override
    public String toString() {
        try {
            return new String(toXml(false), StandardCharsets.UTF_8);
        } catch (XJdfParseException | XJdfValidationException e) {
            return "Error creating an XML preview: " + e.getMessage();
        }
    }

    /**
     * Insert a new process at a position defined by combinedProcessIndex.
     *
     * @param processName          The process name to be added.
     * @param combinedProcessIndex The position where this process should be added.
     */
    public void insertProcessAt(String processName, int combinedProcessIndex) {

        // update XJDF
        this.xjdf.getTypes().add(combinedProcessIndex, processName);

        // update combinedProcessIndex attribute in resource sets where necessary
        this.xjdf.getResourceSet().forEach(resourceSet -> {
            if (resourceSet.getCombinedProcessIndex() != null) {
                resourceSet.setCombinedProcessIndex(new IntegerList(
                        resourceSet.getCombinedProcessIndex().getList().stream()
                                .map(i -> i < combinedProcessIndex ? i : i + 1)
                                .toList()
                ));
            }
        });
    }

    /**
     * Returns the combined process (types) specified in the XJDF Document.
     *
     * @return The combined process specified in this document.
     */
    public List<String> getCombinedProcess() {
        return Collections.unmodifiableList(this.xjdf.getTypes());
    }

    /**
     * Returns the combined-process-index of a given process name.
     *
     * @param processName The process name, for example {@code "Rendering"}.
     * @return The combined process index as integer.
     *
     * @throws XJdfDocumentException in case the process name is not part of {@code XJDF/@Types}.
     */
    public int getCombinedProcessIndex(String processName) throws XJdfDocumentException {

        // check input
        if (StringUtils.isEmpty(processName))
            throw new IllegalArgumentException("ProcessName cannot be null or empty.");

        // find matching process names
        List<String> matchingProcessNames = getCombinedProcess().stream()
                .filter(entry -> StringUtils.equalsIgnoreCase(entry, processName))
                .toList();

        // throw exception in case process name is ambiguous
        if (matchingProcessNames.size() > 1) {
            throw new XJdfDocumentException("ProcessName '" + processName + "' is not unique.");
        } else if (matchingProcessNames.isEmpty()) {
            throw new XJdfDocumentException("ProcessName '" + processName + "' has not been found.");
        }

        // return
        return getCombinedProcess().indexOf(matchingProcessNames.get(0));
    }

    /**
     * Add a general id to the XJDF Document.
     *
     * @param generalID The GeneralID to be added.
     */
    public void addGeneralID(GeneralID generalID) {
        addGeneralIDs(generalID);
    }

    /**
     * Add a general id to the XJDF Document.
     *
     * @param idUsage The IDUsage value.
     * @param idValue The IDValue value.
     */
    public void addGeneralID(String idUsage, String idValue) {
        addGeneralIDs(
                new GeneralID()
                        .withIDUsage(idUsage)
                        .withIDValue(idValue)
        );
    }

    /**
     * Add a general id to the XJDF Document.
     *
     * @param idUsage The IDUsage value.
     * @param idValue The IDValue value.
     */
    public void addGeneralID(String idUsage, Object idValue) {
        addGeneralID(idUsage, idValue.toString());
    }

    /**
     * Add multiple general ids to the XJDF Document.
     *
     * @param generalIDs The GeneralIDs to be added.
     */
    public void addGeneralIDs(GeneralID... generalIDs) {

        // add ids
        xjdf.getGeneralID().addAll(Arrays.asList(generalIDs));

        // sort
        xjdf.getGeneralID().sort(Comparator.comparing(GeneralID::getIDUsage));
    }

    /**
     * Return GeneralID object by IDUsage value.
     *
     * @param idUsage The IDUsage value.
     * @return The GeneralID object.
     */
    public GeneralID getGeneralID(String idUsage) {

        // filter general ids by idusage
        List<GeneralID> generalIDs = xjdf.getGeneralID().stream()
                .filter(generalID -> Objects.equals(generalID.getIDUsage(), idUsage))
                .toList();

        // validate result
        if (generalIDs.size() > 1) {
            throw new IllegalArgumentException("IDUsage '" + idUsage + "' is not unique.");
        }

        // return result
        return generalIDs.isEmpty() ? null : generalIDs.getFirst();
    }

    /**
     * Return the typed value of a GeneralID.
     *
     * @param idUsage The IDUsage value.
     * @param type    The target type of the IDValue value.
     * @param <T> The target type.
     * @return The typed value.
     *
     * @throws IllegalArgumentException in case the value cannot be converted to the target type.
     */
    public <T> T getGeneralID(String idUsage, Class<T> type) {

        // get general id
        GeneralID generalID = getGeneralID(idUsage);

        if (generalID == null) {
            return null;
        }

        // parse value
        T value;

        if (String.class == type) {
            value = (T) generalID.getIDValue();
        } else if (Float.class == type) {
            value = (T) Float.valueOf(generalID.getIDValue());
        } else if (Double.class == type) {
            value = (T) Double.valueOf(generalID.getIDValue());
        } else if (Integer.class == type) {
            value = (T) Integer.valueOf(generalID.getIDValue());
        } else if (Boolean.class == type) {
            value = (T) Boolean.valueOf(generalID.getIDValue());
        } else if (DateTime.class == type) {
            value = (T) new DateTime(generalID.getIDValue());
        } else {
            throw new UnsupportedOperationException("Type '" + type.getSimpleName() + "' is not supported.");
        }

        // return parsed value
        return value;
    }

    /**
     * Remove a GeneralID object by IDUsage.
     *
     * @param idUsage The generalId object's idUsage value.
     * @return true in case the document had contained such a GeneralID.
     */
    public boolean removeGeneralID(String idUsage) {
        return removeGeneralID(
                getGeneralID(idUsage)
        );
    }

    /**
     * Remove a GeneralID object.
     *
     * @param generalID The generalId object to be removed.
     * @return true in case the document had contained such a GeneralID.
     */
    public boolean removeGeneralID(GeneralID generalID) {
        return xjdf.getGeneralID().remove(generalID);
    }

    /**
     * Append Audit elements to the XJDF Document.
     *
     * @param audits The audits to be appended.
     */
    public void addAudits(Audit... audits) {

        // create audit pool if no present
        if (xjdf.getAuditPool() == null) {
            xjdf.setAuditPool(new AuditPool());
        }

        // add audits
        xjdf.getAuditPool().withAudits(audits);
    }

    /**
     * Returns the AuditCreated's header element of the XJDF Document.
     *
     * @return The AuditCreated header element.
     */
    public Header getAuditCreated() {

        // find audit created
        if (xjdf.getAuditPool() != null) {
            for (Audit audit : xjdf.getAuditPool().getAudits()) {
                if (audit instanceof AuditCreated auditCreated) {
                    return auditCreated.getHeader();
                }
            }
        }

        // return null if not present
        return null;
    }

    /**
     * Updates the header of the AuditCreated audit with the current {@link XJdfConstants} values and the current time.
     *
     * <p>
     * Use this method when your application is the creator of the document, for example after loading a template.
     * Do not use it for documents that are only passed through: the XJDF specification requires audit headers to keep
     * the values of the original creator. {@code DeviceID}, {@code AgentName}, {@code AgentVersion} and {@code Time}
     * are updated; all other header attributes are kept. If the document has no AuditCreated audit, one is created as
     * the first audit, together with the AuditPool if necessary.
     * </p>
     *
     * @return The updated AuditCreated header.
     *
     * @throws IllegalArgumentException in case {@link XJdfConstants#DEVICE_ID}, {@link XJdfConstants#AGENT_NAME} or
     *                                  {@link XJdfConstants#AGENT_VERSION} is not set.
     */
    public final Header updateAuditCreated() {

        // default values, validates the constants
        Header defaults = Headers.createDefaultHeader();

        // create audit pool if not present
        if (xjdf.getAuditPool() == null) {
            xjdf.setAuditPool(new AuditPool());
        }

        // find audit created
        AuditCreated auditCreated = null;
        for (Audit audit : xjdf.getAuditPool().getAudits()) {
            if (audit instanceof AuditCreated created) {
                auditCreated = created;
                break;
            }
        }

        // create audit created if not present
        if (auditCreated == null) {
            xjdf.getAuditPool().getAudits().add(0, new AuditCreated().withHeader(defaults));
            return defaults;
        }

        // update header in place
        Header header = auditCreated.getHeader();
        if (header == null) {
            auditCreated.setHeader(defaults);
            return defaults;
        }

        header.setDeviceID(defaults.getDeviceID());
        header.setAgentName(defaults.getAgentName());
        header.setAgentVersion(defaults.getAgentVersion());
        header.setTime(defaults.getTime());

        return header;
    }

    /**
     * Append final products to the XJDF Document.
     *
     * @param finalProducts The final products to be appended.
     */
    public void addFinalProduct(FinalProduct... finalProducts) {
        if (finalProducts == null) return;

        // create product list if noy present
        if (xjdf.getProductList() == null) {
            xjdf.setProductList(new ProductList());
        }

        // add product parts
        for (FinalProduct finalProduct : finalProducts) {
            xjdf.getProductList().withProduct(finalProduct.getProductParts());
        }
    }

    /**
     * Returns a list of all final products contained by the XJDF Document.
     *
     * @return List of final products.
     */
    public List<FinalProduct> getFinalProducts() {
        List<FinalProduct> finalProducts = new ArrayList<>();

        if (xjdf.getProductList() != null) {
            List<Product> productParts = xjdf.getProductList().getProduct();

            for (Product product : productParts) {
                if (product.isIsRoot()) {
                    finalProducts.add(new FinalProduct(product, productParts));
                }
            }
        }

        return finalProducts;
    }

    /**
     * Returns a final products identified by its product id.
     *
     * @param id The product ID.
     * @return The final product if exists. Otherwise null.
     */
    public FinalProduct getFinalProduct(String id) {
        return id == null
                ? null
                : getFinalProducts().stream()
                .filter(finalProduct -> Objects.equals(finalProduct.getId(), id))
                .findFirst()
                .orElse(null);
    }

    /**
     * Add resource set to the xjdf document.
     *
     * @param resourceType The type of the resource set.
     * @param usage        The usgae of the resource set.
     * @return The newly created resource set element.
     */
    public ResourceSet addResourceSet(@NotNull Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage) {
        return addResourceSet(resourceType, usage, null, (IntegerList) null);
    }

    /**
     * Add resource set to the xjdf document.
     *
     * @param resourceType The type of the resource set.
     * @param usage        The usgae of the resource set.
     * @param processUsage The process usage of the resource set
     * @return The newly created resource set element.
     */
    public ResourceSet addResourceSet(@NotNull Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage) {
        return addResourceSet(resourceType, usage, processUsage, (IntegerList) null);
    }

    /**
     * Add resource set to the xjdf document.
     *
     * @param resourceType The type of the resource set.
     * @param usage        The usage of the resource set.
     * @param processUsage The process usage of the resource set.
     * @param processName  The process name used to resolve the combined process index.
     * @return The newly created resource set element.
     *
     * @throws XJdfDocumentException in case the process name is not part of {@code XJDF/@Types}.
     */
    public ResourceSet addResourceSet(@NotNull Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, String processName) throws XJdfDocumentException {
        return addResourceSet(resourceType, usage, processUsage, new IntegerList(getCombinedProcessIndex(processName)));
    }

    /**
     * Add resource set to the xjdf document.
     *
     * @param resourceType           The type of the resource set.
     * @param usage                  The usgae of the resource set.
     * @param processUsage           The process usage of the resource set
     * @param combinedProcessIndices The combined-process-index list.
     * @return The newly created resource set element.
     */
    public ResourceSet addResourceSet(@NotNull Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, IntegerList combinedProcessIndices) {

        // create resource set element
        ResourceSet resourceSet = new ResourceSet();
        resourceSet.setUsage(usage);
        resourceSet.setProcessUsage(processUsage);
        resourceSet.setCombinedProcessIndex(combinedProcessIndices);
        resourceSet.setName(resourceType.getSimpleName());

        // add to document
        addResourceSet(resourceSet);

        // return resource set
        return resourceSet;
    }

    /**
     * Add resource set to the xjdf document.
     *
     * @param resourceSet The resource set to be added.
     */
    public void addResourceSet(ResourceSet resourceSet) {

        if (resourceSet == null) {
            return;
        }

        // add to document
        xjdf.getResourceSet().add(resourceSet);

        // sort resource sets
        Comparator<ResourceSet> usageComparator = (rs1, rs2) -> StringUtils.compare(
                rs1.getUsage() == null ? null : rs1.getUsage().name(),
                rs2.getUsage() == null ? null : rs2.getUsage().name()
        );

        Comparator<ResourceSet> combinedProcessIndexComparator = (rs1, rs2) -> StringUtils.compare(
                rs1.getCombinedProcessIndex() == null ? null : rs1.getCombinedProcessIndex().toString(),
                rs2.getCombinedProcessIndex() == null ? null : rs2.getCombinedProcessIndex().toString()
        );

        xjdf.getResourceSet().sort(Comparator.comparing(ResourceSet::getName)
                .thenComparing(usageComparator)
                .thenComparing(combinedProcessIndexComparator)
        );
    }

    /**
     * Remove a resource set from xjdf document.
     *
     * @param resourceType The resource type of the resource set
     * @return true if this list contained the specified element
     */
    public boolean removeResourceSet(Class<? extends SpecificResource> resourceType) throws XJdfDocumentException {
        return removeResourceSet(
                getResourceSet(resourceType)
        );
    }

    /**
     * Remove a resource set from xjdf document.
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @param processUsage The process usage of the resource set
     * @param processName  The process name of the resource set
     * @return true if this list contained the specified element
     */
    public boolean removeResourceSet(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, String processName) throws XJdfDocumentException {
        return removeResourceSet(
                getResourceSet(resourceType, usage, processUsage, processName)
        );
    }

    /**
     * Remove a resource set from xjdf document.
     *
     * @param resourceType           The resource type of the resource set
     * @param usage                  The usage of the resource set
     * @param processUsage           The process usage of the resource set
     * @param combinedProcessIndices The combined process indexes of the resource set
     * @return true if this list contained the specified element
     */
    public boolean removeResourceSet(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, IntegerList combinedProcessIndices) throws XJdfDocumentException {
        return removeResourceSet(
                getResourceSet(resourceType, usage, processUsage, combinedProcessIndices)
        );
    }

    /**
     * Remove a resource set from xjdf document.
     *
     * @param resourceSet The resource set to be removed.
     * @return true if this list contained the specified element
     */
    public boolean removeResourceSet(ResourceSet resourceSet) {
        return this.xjdf.getResourceSet().remove(resourceSet);
    }

    /**
     * Add a specific resource to a given resource set.
     *
     * @param resourceSet      The given resource set.
     * @param specificResource The specific resource to be added.
     * @return The resource object.
     * @throws XJdfDocumentException Thrown in case of validation issues.
     */
    public Resource addSpecificResource(ResourceSet resourceSet, SpecificResource specificResource) throws XJdfDocumentException {
        return addSpecificResource(resourceSet, specificResource, List.of());
    }

    /**
     * Add a specific resource to a given resource set.
     *
     * @param resourceSet      The given resource set.
     * @param specificResource The specific resource to be added.
     * @param part             A single part tag.
     * @return The resource object.
     * @throws XJdfDocumentException Thrown in case of validation issues.
     */
    public Resource addSpecificResource(ResourceSet resourceSet, SpecificResource specificResource, Part part) throws XJdfDocumentException {
        return addSpecificResource(resourceSet, specificResource, List.of(part));
    }

    /**
     * Add a specific resource to a given resource set.
     *
     * @param resourceSet      The given resource set.
     * @param specificResource The specific resource to be added.
     * @param parts            Partitioning of the specific resource.
     * @return The resource object.
     */
    public Resource addSpecificResource(ResourceSet resourceSet, SpecificResource specificResource, List<Part> parts) {

        // resource type validation
        if (!Objects.equals(resourceSet.getName(), specificResource.getClass().getSimpleName())) {
            throw new IllegalArgumentException("Resource type does not match ResourceSet type.");
        }

        // create resource element and add specific one
        String paramName = specificResource.getClass().getSimpleName();
        QName qname = new QName(XJdfConstants.NAMESPACE_JDF20, paramName);
        JAXBElement<SpecificResource> specificResourceJaxB = new JAXBElement(
                qname,
                SpecificResource.class,
                null,
                specificResource
        );

        Resource resource = new Resource();

        for (Part part : parts) {
            resource.getPart().add(part);
        }

        resource.setSpecificResource(specificResourceJaxB);

        // add and return resource
        return addResource(resourceSet, resource);
    }

    /**
     * Add a resource to a given resource set.
     *
     * @param resourceSet The given resource set.
     * @param resource    The resource to be added.
     * @return The resource.
     */
    public Resource addResource(ResourceSet resourceSet, Resource resource) {

        // resource type validation
        if (!Objects.equals(resourceSet.getName(), resource.getSpecificResource().getValue().getClass().getSimpleName())) {
            throw new IllegalArgumentException("Resource type does not match ResourceSet type.");
        }

        // add resource
        resourceSet.getResource().add(resource);

        // return resource
        return resource;
    }

    /**
     * Returns the resource set of a specific resource.
     *
     * @param resourceType The resource type of the specific resource
     * @return The resource set matching the parameters.
     */
    public ResourceSet getResourceSet(Class<? extends SpecificResource> resourceType) throws XJdfDocumentException {
        return getResourceSet(resourceType, null, null, (IntegerList) null);
    }

    /**
     * Returns the resource set of a specific resource.
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @return The resource set matching the parameters.
     */
    public ResourceSet getResourceSet(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage) throws XJdfDocumentException {
        return getResourceSet(resourceType, usage, null, (IntegerList) null);
    }

    /**
     * Returns the resource set of a specific resource.
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @param processUsage The process usage of the resource set
     * @return The resource set matching the parameters.
     */
    public ResourceSet getResourceSet(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage) throws XJdfDocumentException {
        return getResourceSet(resourceType, usage, processUsage, (IntegerList) null);
    }

    /**
     * Returns the resource set of a specific resource.
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @param processUsage The process usage of the resource set
     * @param processName  The linked process name (via CombinedProcessIndex).
     * @return The resource set matching the parameters.
     */
    public ResourceSet getResourceSet(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, String processName) throws XJdfDocumentException {
        return getResourceSet(resourceType, usage, processUsage, new IntegerList(getCombinedProcessIndex(processName)));
    }

    /**
     * Returns the matching resource set.
     *
     * @param resourceType           The resource type of the resource set
     * @param usage                  The usage of the resource set
     * @param processUsage           The process usage of the resource set
     * @param combinedProcessIndices The combined process indexes of the resource set
     * @return The matching resource set
     * @throws XJdfDocumentException Thrown in case the resource set cannot be identified uniquely
     */
    public ResourceSet getResourceSet(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, IntegerList combinedProcessIndices) throws XJdfDocumentException {

        // find resource set
        List<ResourceSet> resourceSets = this.xjdf.getResourceSet().stream()
                .filter(resourceSet -> Objects.equals(resourceSet.getName(), resourceType.getSimpleName()))
                .filter(resourceSet -> usage == null || Objects.equals(resourceSet.getUsage(), usage))
                .filter(resourceSet -> Objects.equals(resourceSet.getProcessUsage(), processUsage))
                .filter(resourceSet -> combinedProcessIndices == null || Objects.equals(resourceSet.getCombinedProcessIndex(), combinedProcessIndices))
                .toList();

        // ambiguity check
        if (resourceSets.size() > 1) {
            throw new XJdfDocumentException("ResourceSet '" + resourceType.getSimpleName() + "' is ambiguous.");
        }

        // return result
        return resourceSets.isEmpty() ? null : resourceSets.get(0);
    }


    /**
     * Return the list of parts for a given resource set.
     *
     * @param resourceType The resource type of the resource set
     * @return List of part elements in the resource set.
     */
    public List<Part> getParts(Class<? extends SpecificResource> resourceType) throws XJdfDocumentException {
        return getParts(getResourceSet(resourceType, null, null, (IntegerList) null));
    }

    /**
     * Return the list of parts for a given resource set.
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @return List of part elements in the resource set.
     */
    public List<Part> getParts(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage) throws XJdfDocumentException {
        return getParts(getResourceSet(resourceType, usage, null, (IntegerList) null));
    }

    /**
     * Return the list of parts for a given resource set.
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @param processUsage The process usage of the resource set
     * @param processName  The combined process indexes of the resource set
     * @return List of part elements in the resource set.
     */
    public List<Part> getParts(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, String processName) throws XJdfDocumentException {
        return getParts(getResourceSet(resourceType, usage, processUsage, new IntegerList(getCombinedProcessIndex(processName))));
    }

    /**
     * Return the list of parts for a given resource set.
     *
     * @param resourceSet The resource set to be analyzed.
     * @return List of part elements in the resource set.
     */
    public List<Part> getParts(ResourceSet resourceSet) {
        List<Part> parts = new ArrayList<>();

        resourceSet.getResource().forEach(resource -> {
            if (resource.getPart().isEmpty()) {
                parts.add(null);
            } else {
                parts.addAll(resource.getPart());
            }
        });

        return parts;
    }

    /**
     * Returns the generic resources of a resource set for a given specific resource.
     *
     * @param resourceType the specific resource.
     * @return List of resources of the resource set matching the part keys.
     */
    public List<Resource> getResources(Class<? extends SpecificResource> resourceType) throws XJdfDocumentException {
        return getResources(resourceType, null);
    }

    /**
     * Returns the generic resources of a resource set for a given specific resource by part keys.
     *
     * @param resourceType the specific resource.
     * @param part         The given Partition Keys used to identify a particular Resource
     * @return List of resources of the resource set matching the part keys.
     */
    public List<Resource> getResources(Class<? extends SpecificResource> resourceType, Part part) throws XJdfDocumentException {
        ResourceSet resourceSet = getResourceSet(resourceType);
        return getResources(resourceSet, part);
    }

    /**
     * Returns the generic resources of a given resource set by part keys.
     *
     * @param resourceSet the given resource set.
     * @param part        The given Partition Keys used to identify a particular Resource
     * @return List of resources of the resource set matching the part keys.
     */
    public List<Resource> getResources(ResourceSet resourceSet, Part part) {
        List<Resource> result = null;

        if (resourceSet != null) {
            result = Partitions.getResourcesByPart(resourceSet, part);
        }

        return result;
    }

    /**
     * Identifies and returns the first matching specific resource within a resource set using partition keys.
     *
     * @param resourceType The class of the specific resource.
     * @param part         The given Partition Keys used to identify a particular Resource
     * @return The first Resource identified using partition keys.
     */
    public Resource getResource(Class<? extends SpecificResource> resourceType, Part part) throws XJdfDocumentException {
        ResourceSet resourceSet = getResourceSet(resourceType);
        return getResource(resourceSet, part);
    }

    /**
     * Identifies and returns the first matching specific resource within a resource set using partition keys.
     *
     * @param resourceSet The given resource set
     * @param part        The given Partition Keys used to identify a particular Resource
     * @return The first Resource identified using partition keys within a given resource set.
     */
    public Resource getResource(ResourceSet resourceSet, Part part) {
        Resource result = null;

        if (resourceSet != null) {
            result = Partitions.getResourceByPart(resourceSet, part);
        }

        return result;
    }

    /**
     * Returns a resource found by params.
     *
     * @param resourceType The resource type of the resource set
     * @return The resource object.
     */
    public Resource getResource(Class<? extends SpecificResource> resourceType) throws XJdfDocumentException {
        return getResource(resourceType, null, null, (IntegerList) null);
    }

    /**
     * Returns a resource found by params.
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @return The resource object.
     */
    public Resource getResource(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage) throws XJdfDocumentException {
        return getResource(resourceType, usage, null, (IntegerList) null);
    }

    /**
     * Returns a resource found by params.
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @param processUsage The process usage of the resource set
     * @return The resource object.
     */
    public Resource getResource(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage) throws XJdfDocumentException {
        return getResource(resourceType, usage, processUsage, (IntegerList) null);
    }

    /**
     * Returns a resource found by params.
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @param processUsage The process usage of the resource set
     * @param processName  The combined process indexes of the resource set
     * @return The resource object.
     */
    public Resource getResource(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, String processName) throws XJdfDocumentException {
        return getResource(resourceType, usage, processUsage, new IntegerList(getCombinedProcessIndex(processName)));
    }

    /**
     * Returns a resource found by params.
     *
     * @param resourceType           The resource type of the resource set
     * @param usage                  The usage of the resource set
     * @param processUsage           The process usage of the resource set
     * @param combinedProcessIndices The combined process indexes of the resource set
     * @return The resource object.
     */
    public Resource getResource(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, IntegerList combinedProcessIndices) throws XJdfDocumentException {

        // find resource set
        ResourceSet resourceSet = getResourceSet(resourceType, usage, processUsage, combinedProcessIndices);

        if (resourceSet == null) {
            return null;
        }

        // ambiguity check
        if (resourceSet.getResource().size() > 1) {
            throw new XJdfDocumentException("Resource '" + resourceType.getSimpleName() + "' is ambiguous.");
        }

        // return result
        return resourceSet.getResource().isEmpty() ? null : resourceSet.getResource().get(0);
    }

    /**
     * Returns a resource found by its unique identifier (ID or ExternalID).
     *
     * @param id The resource's unique identifier (ID or ExternalID).
     * @return The resource object.
     */
    public Resource getResource(String id) {
        List<Resource> matchingResources = new ArrayList<>();

        // find matching resources
        this.xjdf.getResourceSet().forEach(resourceSet -> resourceSet.getResource()
                .forEach(resource -> {
                    if (Objects.equals(resource.getID(), id) || Objects.equals(resource.getExternalID(), id)) {
                        matchingResources.add(resource);
                    }
                })
        );

        // validate result
        if (matchingResources.size() > 1) {
            throw new IllegalArgumentException("Multiple matching resources has been found. ID must be unique within the XJDF Document.");
        }

        // return result
        return matchingResources.size() == 1 ? matchingResources.get(0) : null;
    }

    /**
     * Remove resource from a given resource set by part.
     *
     * @param resourceSet The resource set
     * @param part        The partitioning of the resource to be deleted.
     * @return true in case the resource set contained such an elements
     */
    public boolean removeResource(ResourceSet resourceSet, Part part) {
        Resource resource = getResource(resourceSet, part);
        return resourceSet.getResource().remove(resource);
    }

    /**
     * Returns the specific resources of a resource set.
     *
     * @param resourceType the specific resource.
     * @param <T> The specific resource type.
     * @return List of resources of the resource set.
     *
     * @throws XJdfDocumentException in case no unique resource set exists for the type.
     */
    public <T extends SpecificResource> List<T> getSpecificResources(Class<T> resourceType) throws XJdfDocumentException {
        return getSpecificResources(resourceType, null);
    }

    /**
     * Returns the specific resources of a resource set for given partition keys.
     *
     * @param resourceType the specific resource.
     * @param part         The given partition.
     * @param <T> The specific resource type.
     * @return List of resources of the resource set.
     *
     * @throws XJdfDocumentException in case no unique resource set exists for the type.
     */
    public <T extends SpecificResource> List<T> getSpecificResources(Class<T> resourceType, Part part) throws XJdfDocumentException {
        ResourceSet resourceSet = getResourceSet(resourceType);
        return getSpecificResources(resourceSet, part);
    }

    /**
     * Returns the specific resources of a resource set for given partition keys.
     *
     * @param resourceSet the resource set.
     * @param part        The given partition.
     * @param <T> The specific resource type.
     * @return List of resources of the resource set.
     */
    public <T extends SpecificResource> List<T> getSpecificResources(ResourceSet resourceSet, Part part) {
        List<Resource> resources = getResources(resourceSet, part);

        if (resources == null) {
            return null;
        }

        return resources.stream()
                .map(resource -> (T) resource.getSpecificResource().getValue())
                .collect(Collectors.toList());
    }

    /**
     * Identifies and returns the first matching specific resource within a resource set using partition keys.
     *
     * @param resourceType The type of the specific resource.
     * @param part         The given partition keys used to identify a particular resource.
     * @param <T> The specific resource type.
     * @return The first specific resource identified using partition keys.
     *
     * @throws XJdfDocumentException in case no unique resource set exists for the type.
     */
    public <T extends SpecificResource> T getSpecificResource(Class<T> resourceType, Part part) throws XJdfDocumentException {
        ResourceSet resourceSet = getResourceSet(resourceType);
        return getSpecificResource(resourceSet, part);

    }

    /**
     * Identifies and returns the first matching specific resource within a resource set using partition keys.
     *
     * @param resourceSet The resource set.
     * @param part        The given partition keys used to identify a particular resource.
     * @param <T> The specific resource type.
     * @return The first specific resource identified using partition keys.
     *
     * @throws XJdfDocumentException in case more than one resource matches the partition.
     */
    public <T extends SpecificResource> T getSpecificResource(ResourceSet resourceSet, Part part) throws XJdfDocumentException {
        Resource resource = getResource(resourceSet, part);

        return resource == null ? null : (T) resource.getSpecificResource().getValue();
    }

    /**
     * Returns a specific resource found by id.
     *
     * @param resourceId The resource's unique identifier.
     * @param <T> The specific resource type.
     * @return The specific resource object, or null if no resource with the ID exists.
     */
    public <T extends SpecificResource> T getSpecificResource(String resourceId) {
        Resource resource = getResource(resourceId);
        return resource == null ? null : (T) resource.getSpecificResource().getValue();
    }

    /**
     * Identifies and returns the first matching specific resource within the given resource set.
     *
     * @param resourceType The class of the specific resource.
     * @param <T> The specific resource type.
     * @return The first specific resource identified using partition keys.
     *
     * @throws XJdfDocumentException in case no unique resource set exists for the type.
     */
    public <T extends SpecificResource> T getSpecificResource(Class<T> resourceType) throws XJdfDocumentException {
        return getSpecificResource(resourceType, null, null, (IntegerList) null);
    }

    /**
     * Returns a specific resource found by params.
     *
     * @param resourceType The resource type of the resource set.
     * @param usage        The usage of the resource set.
     * @param <T> The specific resource type.
     * @return The specific resource object.
     *
     * @throws XJdfDocumentException in case no unique resource set matches the parameters.
     */
    public <T extends SpecificResource> T getSpecificResource(Class<T> resourceType, ResourceSet.Usage usage) throws XJdfDocumentException {
        return getSpecificResource(resourceType, usage, null, (IntegerList) null);
    }

    /**
     * Returns a specific resource found by params.
     *
     * @param resourceType The resource type of the resource set.
     * @param usage        The usage of the resource set.
     * @param processUsage The process usage of the resource set.
     * @param <T> The specific resource type.
     * @return The specific resource object.
     *
     * @throws XJdfDocumentException in case no unique resource set matches the parameters.
     */
    public <T extends SpecificResource> T getSpecificResource(Class<T> resourceType, ResourceSet.Usage usage, String processUsage) throws XJdfDocumentException {
        return getSpecificResource(resourceType, usage, processUsage, (IntegerList) null);
    }

    /**
     * Returns a specific resource found by params.
     *
     * @param resourceType The resource type of the resource set.
     * @param usage        The usage of the resource set.
     * @param processUsage The process usage of the resource set.
     * @param processName  The process name used to resolve the combined process index.
     * @param <T> The specific resource type.
     * @return The specific resource object.
     *
     * @throws XJdfDocumentException in case no unique resource set matches the parameters.
     */
    public <T extends SpecificResource> T getSpecificResource(Class<T> resourceType, ResourceSet.Usage usage, String processUsage, String processName) throws XJdfDocumentException {
        return getSpecificResource(resourceType, usage, processUsage, new IntegerList(getCombinedProcessIndex(processName)));
    }

    /**
     * Returns a specific resource found by params.
     *
     * @param resourceType           The resource type of the resource set.
     * @param usage                  The usage of the resource set.
     * @param processUsage           The process usage of the resource set.
     * @param combinedProcessIndices The combined process indexes of the resource set.
     * @param <T> The specific resource type.
     * @return The specific resource object.
     *
     * @throws XJdfDocumentException in case no unique resource set matches the parameters.
     */
    public <T extends SpecificResource> T getSpecificResource(Class<T> resourceType, ResourceSet.Usage usage, String processUsage, IntegerList combinedProcessIndices) throws XJdfDocumentException {
        Resource resource = getResource(resourceType, usage, processUsage, combinedProcessIndices);
        return resource == null ? null : (T) resource.getSpecificResource().getValue();
    }

    /**
     * Returns the PartAmount of the first matching specific resource within a resource set using partition keys.
     *
     * @param resourceSet The given resource set
     * @param part        The given Partition Keys used to identify a particular Resource
     * @return The PartAmount of the first Resource identified using partition keys within a given resource set.
     */
    public PartAmount getPartAmount(ResourceSet resourceSet, Part part) throws XJdfDocumentException {
        Resource resource = getResource(resourceSet, part);
        return getPartAmount(resource);
    }

    /**
     * Returns the PartAmount of the first matching specific resource within a resource set using partition keys.
     *
     * @param resourceType The class of the specific resource.
     * @param part         The given Partition Keys used to identify a particular Resource
     * @return The first Resource identified using partition keys.
     */
    public PartAmount getPartAmount(Class<? extends SpecificResource> resourceType, Part part) throws XJdfDocumentException {
        Resource resource = getResource(resourceType, part);
        return getPartAmount(resource);
    }

    /**
     * Returns the PartAmount of the resource found by params .
     *
     * @param resourceType The resource type of the resource set
     * @return The PartAmount of the identified resource.
     */
    public PartAmount getPartAmount(Class<? extends SpecificResource> resourceType) throws XJdfDocumentException {
        return getPartAmount(resourceType, null, null, (IntegerList) null);
    }

    /**
     * Returns the PartAmount of the resource found by params .
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @return The PartAmount of the identified resource.
     */
    public PartAmount getPartAmount(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage) throws XJdfDocumentException {
        return getPartAmount(resourceType, usage, null, (IntegerList) null);
    }

    /**
     * Returns the PartAmount of the resource found by params .
     *
     * @param resourceType The resource type of the resource set
     * @param usage        The usage of the resource set
     * @param processUsage The process usage of the resource set
     * @param processName  The combined process indexes of the resource set
     * @return The PartAmount of the identified resource.
     */
    public PartAmount getPartAmount(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, String processName) throws XJdfDocumentException {
        return getPartAmount(resourceType, usage, processUsage, new IntegerList(getCombinedProcessIndex(processName)));
    }

    /**
     * Returns the PartAmount of the resource found by params .
     *
     * @param resourceType           The resource type of the resource set
     * @param usage                  The usage of the resource set
     * @param processUsage           The process usage of the resource set
     * @param combinedProcessIndices The combined process indexes of the resource set
     * @return The first Resource identified using partition keys.
     */
    public PartAmount getPartAmount(Class<? extends SpecificResource> resourceType, ResourceSet.Usage usage, String processUsage, IntegerList combinedProcessIndices) throws XJdfDocumentException {
        Resource resource = getResource(resourceType, usage, processUsage, combinedProcessIndices);
        return getPartAmount(resource);
    }

    /**
     * Returns the PartAmount of a resource found by id.
     *
     * @param resourceId The resource's unique identifier.
     * @return The PartAmount object of the identified resource object.
     */
    public PartAmount getPartAmount(String resourceId) throws XJdfDocumentException {
        Resource resource = getResource(resourceId);
        return getPartAmount(resource);
    }

    /**
     * Returns the PartAmount of a given resource.
     *
     * @param resource The resource object to be analyzed.
     * @return The PartAmount object if present.
     * @throws XJdfDocumentException In case multiple PartAmount element exist.
     */
    public PartAmount getPartAmount(Resource resource) throws XJdfDocumentException {

        // return null if there is no amount pool present.
        if (resource.getAmountPool() == null) {
            return null;
        }

        // ensure 0 or 1 results
        if (resource.getAmountPool().getPartAmount().size() > 1) {
            throw new XJdfDocumentException("PartAmount in selected resource is ambiguous.");
        }

        // return result
        return resource.getAmountPool().getPartAmount().size() == 1
                ? resource.getAmountPool().getPartAmount().getFirst()
                : null;
    }
}
