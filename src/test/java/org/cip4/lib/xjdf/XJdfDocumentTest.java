package org.cip4.lib.xjdf;

import org.cip4.lib.xjdf.exception.XJdfDocumentException;
import org.cip4.lib.xjdf.exception.XJdfInitException;
import org.cip4.lib.xjdf.exception.XJdfParseException;
import org.cip4.lib.xjdf.schema.*;
import org.cip4.lib.xjdf.schema.ResourceSet.Usage;
import org.cip4.lib.xjdf.type.DateTime;
import org.cip4.lib.xjdf.type.IntegerList;
import org.cip4.lib.xjdf.type.URI;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.parallel.ExecutionMode.SAME_THREAD;

@Execution(SAME_THREAD)
public class XJdfDocumentTest {


    @BeforeAll
    static void initTests() {
        XJdfConstants.AGENT_NAME = "MY_AGENT";
        XJdfConstants.AGENT_VERSION = "MY_AGENT_VERSION";
        XJdfConstants.DEVICE_ID = "MY_DEVICE";
    }

    @Test
    public void addFinalProduct_0() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();

        // act
        xJdfDocument.addFinalProduct(null);

        // assert
        assertEquals(0, xJdfDocument.getFinalProducts().size(), "Number of final products is wrong");

    }

    @Test
    public void getFinalProduct_1() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();

        FinalProduct finalProduct_1 = new FinalProduct(42, "P1");
        finalProduct_1.setId("1");
        xJdfDocument.addFinalProduct(finalProduct_1);

        FinalProduct finalProduct_2 = new FinalProduct(84, "P2");
        finalProduct_2.setId("2");
        xJdfDocument.addFinalProduct(finalProduct_2);

        // act
        FinalProduct finalProduct = xJdfDocument.getFinalProduct("2");

        // assert
        assertEquals("P2", finalProduct.getDescriptiveName(), "Product is wrong");

    }

    @Test
    public void getFinalProduct_2() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();

        FinalProduct finalProduct_1 = new FinalProduct(42, "P1");
        finalProduct_1.setId("1");
        xJdfDocument.addFinalProduct(finalProduct_1);

        FinalProduct finalProduct_2 = new FinalProduct(84, "P2");
        finalProduct_2.setId("2");
        xJdfDocument.addFinalProduct(finalProduct_2);

        // act
        FinalProduct finalProduct = xJdfDocument.getFinalProduct("3");

        // assert
        assertNull(finalProduct, "Product is wrong");
    }

    @Test
    public void getFinalProduct_3() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();

        FinalProduct finalProduct_1 = new FinalProduct(42, "P1");
        xJdfDocument.addFinalProduct(finalProduct_1);

        FinalProduct finalProduct_2 = new FinalProduct(84, "P2");
        finalProduct_2.setId("2");
        xJdfDocument.addFinalProduct(finalProduct_2);

        // act
        FinalProduct finalProduct = xJdfDocument.getFinalProduct(null);

        // assert
        assertNull(finalProduct, "Product is wrong");
    }

    @Test
    public void addResourceSet_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        ResourceSet resourceSet = xJdfDocument.addResourceSet(Preview.class, Usage.INPUT);

        // assert
        assertEquals("Preview", resourceSet.getName(), "Name of the resource set is wrong.");
        assertEquals(Usage.INPUT, resourceSet.getUsage(), "Usage of the resource set is wrong.");
        assertTrue(xJdfDocument.getXJdf().getResourceSet().contains(resourceSet),
            "The resource set is not part of the document.");
    }

    @Test
    public void addSpecificResource_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        ResourceSet resourceSet = xJdfDocument.addResourceSet(Preview.class, null, null, (IntegerList) null);

        Preview preview = new Preview();

        // act
        Resource resource = xJdfDocument.addSpecificResource(resourceSet, preview, List.of());

        // assert
        assertNotNull(resource, "Resource is null.");
        assertSame(preview, resource.getSpecificResource().getValue(), "The specific resource was not wrapped.");
        assertTrue(resourceSet.getResource().contains(resource), "The resource is not part of the resource set.");
    }

    @Test
    public void getResourceSet_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        ResourceSet resourceSet = xJdfDocument.getResourceSet(BinderySignature.class);

        // assert
        assertNotNull(resourceSet, "ResourceSet is null.");
        assertEquals("BinderySignature", resourceSet.getName(), "Name is wrong.");
        assertEquals(3, resourceSet.getResource().size(), "Number of resources is wrong.");
    }

    @Test
    public void getResourceSet_2() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        ResourceSet resourceSet = xJdfDocument.getResourceSet(Contact.class);

        // assert
        assertNull(resourceSet, "ResourceSet is not null.");
    }

    @Test
    public void getResourceSet_3() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        Throwable t = assertThrows(XJdfDocumentException.class, () -> xJdfDocument.getResourceSet(Component.class));

        // assert
        assertEquals("ResourceSet 'Component' is ambiguous.", t.getMessage(), "Message is wrong.");
    }

    @Test
    public void getResourceSet_4() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        ResourceSet componentResourceSet = xJdfDocument.getResourceSet(Component.class, null, null, "Cutting");

        // assert
        assertNotNull(componentResourceSet, "ResourceSet is null.");
    }

    @Test
    public void getResourceSet_5() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        ResourceSet componentResourceSet = xJdfDocument.getResourceSet(Component.class, Usage.INPUT, null, "Cutting");

        // assert
        assertNull(componentResourceSet, "ResourceSet is not null.");
    }

    @Test
    public void getResourceSet_6() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        ResourceSet componentResourceSet = xJdfDocument.getResourceSet(Layout.class, Usage.INPUT, null, "Cutting");

        // assert
        assertNull(componentResourceSet, "ResourceSet is not null.");
    }

    @Test
    public void getCombinedProcessIndex_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        int result = xJdfDocument.getCombinedProcessIndex("ConventionalPrinting");

        // assert
        assertEquals(0, result, "CombinedProcessIndex is wrong.");
    }

    @Test
    public void getCombinedProcessIndex_2() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        int result = xJdfDocument.getCombinedProcessIndex("cutting");

        // assert
        assertEquals(1, result, "CombinedProcessIndex is wrong.");
    }

    @Test
    public void getCombinedProcessIndex_3() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        Throwable t = assertThrows(XJdfDocumentException.class, () -> xJdfDocument.getCombinedProcessIndex("Folding"));

        // assert
        assertEquals("ProcessName 'Folding' has not been found.", t.getMessage(), "Exception message is wrong.");
    }

    @Test
    public void getCombinedProcessIndex_4() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("JOB_ID", "ConventionalPrinting", "Cutting", "Folding", "Cutting");

        // act
        Throwable t = assertThrows(XJdfDocumentException.class, () -> xJdfDocument.getCombinedProcessIndex("Cutting"));

        // assert
        assertEquals("ProcessName 'Cutting' is not unique.", t.getMessage(), "Exception message is wrong.");
    }

    @Test
    public void getCombinedProcessIndex_5() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("JOB_ID", "ConventionalPrinting", "Cutting", "Folding", "Cutting");

        // act
        Throwable t = assertThrows(IllegalArgumentException.class, () -> xJdfDocument.getCombinedProcessIndex(null));

        // assert
        assertEquals("ProcessName cannot be null or empty.", t.getMessage(), "Exception message is wrong.");
    }

    @Test
    public void getCombinedProcessIndex_6() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("JOB_ID", "ConventionalPrinting", "Cutting", "Folding", "Cutting");

        // act
        Throwable t = assertThrows(IllegalArgumentException.class, () -> xJdfDocument.getCombinedProcessIndex(""));

        // assert
        assertEquals("ProcessName cannot be null or empty.", t.getMessage(), "Exception message is wrong.");
    }

    @Test
    public void getResources_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        Part part = new Part().withBinderySignatureID("BS-2");

        // act
        Resource resource = xJdfDocument.getResource(BinderySignature.class, part);

        // assert
        assertNotNull(resource, "Resource is null.");

        BinderySignature binderySignature = (BinderySignature) resource.getSpecificResource().getValue();
        assertEquals("F6-1", binderySignature.getFoldCatalog(), "FoldCatalog is wrong.");
    }

    @Test
    public void createXJDF_1() throws Exception {

        // ARRANGE
        XJdfDocument xJdfDocument = new XJdfDocument("JOB_ID", "ConventionalPrinting", "Cutting");

        // resources simple
        ResourceSet nodeInfoResourceSet = xJdfDocument.addResourceSet(NodeInfo.class, Usage.INPUT);

        xJdfDocument.addSpecificResource(
                nodeInfoResourceSet,
                new NodeInfo()
                        .withEnd(new DateTime(2018, 7, 23, 9, 23, 0))
        );

        // resources multiple
        ResourceSet runListResourceSet = xJdfDocument.addResourceSet(RunList.class, Usage.INPUT);

        xJdfDocument.addSpecificResource(
                runListResourceSet,
                new RunList().withFileSpec(new FileSpec()
                        .withURL(new URI("https://example.org/front.pdf"))),
                new Part().withSide(Side.FRONT)
        );

        xJdfDocument.addSpecificResource(
                runListResourceSet,
                new RunList().withFileSpec(new FileSpec()
                        .withURL(new URI("https://example.org/back.pdf"))),
                new Part().withSide(Side.BACK)
        );

        // ACT

        // ASSERT

        assertEquals("NodeInfo", xJdfDocument.getXJdf().getResourceSet().get(0).getName(), "ResourceSet is wrong.");
        assertEquals("RunList", xJdfDocument.getXJdf().getResourceSet().get(1).getName(), "ResourceSet is wrong.");
    }

    @Test
    public void createXJDF_2() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("JOB_42", "ConventionalPrinting", "Cutting");

        ResourceSet previewResourceSet = xJdfDocument.addResourceSet(Preview.class, Usage.INPUT, null, "Cutting");

        xJdfDocument.addSpecificResource(
                previewResourceSet,
                new Preview().withFileSpec(new FileSpec().withURL(new URI("https://cip4.example.org/identification.pdf"))),
                new Part().withPreviewType(Part.PreviewType.IDENTIFICATION)
        );
        xJdfDocument.addSpecificResource(
                previewResourceSet,
                new Preview().withFileSpec(new FileSpec().withURL(new URI("https://cip4.example.org/preview.pdf"))),
                new Part().withPreviewType(Part.PreviewType.THUMB_NAIL)
        );

        ResourceSet runListResourceSet = xJdfDocument.addResourceSet(RunList.class, Usage.OUTPUT);

        xJdfDocument.addSpecificResource(
                runListResourceSet,
                new RunList().withFileSpec(new FileSpec().withURL(new URI("https://cip4.example.org/artwork.pdf")))
        );

        // act

        // assert

        assertEquals("Preview", xJdfDocument.getXJdf().getResourceSet().get(0).getName(), "ResourceSet is wrong.");
        assertEquals(new IntegerList(1), xJdfDocument.getXJdf().getResourceSet().get(0).getCombinedProcessIndex(), "CombinedProcessIndex is wrong.");
        assertEquals(Usage.INPUT, xJdfDocument.getXJdf().getResourceSet().get(0).getUsage(), "Usage is wrong.");

        assertEquals("RunList", xJdfDocument.getXJdf().getResourceSet().get(1).getName(), "ResourceSet is wrong.");
        assertEquals(Usage.OUTPUT, xJdfDocument.getXJdf().getResourceSet().get(1).getUsage(), "CombinedProcessIndex is wrong.");
    }

    @Test
    public void createXJDF_4() throws Exception {

        // arrange

        // act
        Exception exception = assertThrows(XJdfParseException.class, () -> {
            new XJdfDocument((byte[]) null);
        });

        // assert
        assertEquals("Cannot read an XML byte array of null.", exception.getMessage());
    }

    @Test
    public void getAuditCreated_1() throws XJdfInitException {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("42", "Product");

        // act
        Header actual = xJdfDocument.getAuditCreated();

        // assert
        assertEquals("MY_DEVICE", actual.getDeviceID(), "Device Id is wrong.");
        assertEquals("MY_AGENT", actual.getAgentName(), "Agent Name is wrong.");
        assertEquals("MY_AGENT_VERSION", actual.getAgentVersion(), "Agent Version is wrong.");
    }

    @Test
    public void getAuditCreated_2() throws XJdfInitException {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();
        xJdfDocument.getXJdf().setAuditPool(null);

        // act
        Header actual = xJdfDocument.getAuditCreated();

        // assert
        assertNull(actual, "AuditCreated is not null.");
    }

    @Test
    public void updateAuditCreated_1() throws Exception {

        // arrange
        XJdfDocument template = new XJdfDocument("42", "Product");
        Header templateHeader = template.getAuditCreated();
        templateHeader.setDeviceID("OLD_DEVICE");
        templateHeader.setAgentName("OLD_AGENT");
        templateHeader.setAgentVersion("OLD_VERSION");
        templateHeader.setTime(new DateTime(946684800000L));
        XJdfDocument xJdfDocument = new XJdfDocument(template.toXml());
        Header before = xJdfDocument.getAuditCreated();
        Instant oldTime = before.getTime().toInstant();

        // act
        Header actual = xJdfDocument.updateAuditCreated();

        // assert
        assertSame(before, actual, "Header object is not the same.");
        assertEquals("MY_DEVICE", actual.getDeviceID(), "Device Id is wrong.");
        assertEquals("MY_AGENT", actual.getAgentName(), "Agent Name is wrong.");
        assertEquals("MY_AGENT_VERSION", actual.getAgentVersion(), "Agent Version is wrong.");
        assertTrue(actual.getTime().toInstant().isAfter(oldTime), "Time was not updated.");
    }

    @Test
    public void updateAuditCreated_2() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("42", "Product");
        xJdfDocument.getAuditCreated()
                .withAuthor("MY_AUTHOR")
                .withDescriptiveName("MY_PRODUCT")
                .withID("HEADER_ID");

        // act
        Header actual = xJdfDocument.updateAuditCreated();

        // assert
        assertEquals("MY_AUTHOR", actual.getAuthor(), "Author is wrong.");
        assertEquals("MY_PRODUCT", actual.getDescriptiveName(), "DescriptiveName is wrong.");
        assertEquals("HEADER_ID", actual.getID(), "ID is wrong.");
        assertEquals("MY_DEVICE", actual.getDeviceID(), "Device Id is wrong.");
    }

    @Test
    public void updateAuditCreated_3() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();
        xJdfDocument.getXJdf().setAuditPool(null);

        // act
        Header actual = xJdfDocument.updateAuditCreated();

        // assert
        assertEquals(1, xJdfDocument.getXJdf().getAuditPool().getAudits().size(), "Number of audits is wrong.");
        assertSame(actual, xJdfDocument.getAuditCreated(), "Header of AuditCreated is wrong.");
        assertEquals("MY_DEVICE", actual.getDeviceID(), "Device Id is wrong.");
    }

    @Test
    public void updateAuditCreated_4() throws Exception {

        // arrange
        AuditNotification notification = new AuditNotification();
        XJdfDocument xJdfDocument = new XJdfDocument();
        xJdfDocument.getXJdf().setAuditPool(new AuditPool().withAudits(notification));

        // act
        Header actual = xJdfDocument.updateAuditCreated();

        // assert
        List<Audit> audits = xJdfDocument.getXJdf().getAuditPool().getAudits();
        assertEquals(2, audits.size(), "Number of audits is wrong.");
        assertInstanceOf(AuditCreated.class, audits.get(0), "First audit is not AuditCreated.");
        assertSame(notification, audits.get(1), "Second audit is wrong.");
        assertSame(actual, xJdfDocument.getAuditCreated(), "Header of AuditCreated is wrong.");
    }

    @Test
    public void updateAuditCreated_5() throws Exception {

        // arrange
        String deviceId = XJdfConstants.DEVICE_ID;
        XJdfDocument xJdfDocument = new XJdfDocument("42", "Product");
        Header header = xJdfDocument.getAuditCreated();
        XJdfConstants.DEVICE_ID = "";

        // act and assert
        try {
            assertThrows(IllegalArgumentException.class, xJdfDocument::updateAuditCreated);
            assertEquals("MY_DEVICE", header.getDeviceID(), "Header was modified.");
        } finally {
            XJdfConstants.DEVICE_ID = deviceId;
        }
    }

    @Test
    public void updateAuditCreated_6() throws Exception {

        // arrange
        XJdfDocument template = new XJdfDocument("42", "Product");
        template.getAuditCreated().setDeviceID("OLD_DEVICE");
        XJdfDocument xJdfDocument = new XJdfDocument(template.toXml());

        // act
        xJdfDocument.updateAuditCreated();
        byte[] xml = xJdfDocument.toXml();
        Header actual = new XJdfDocument(xml).getAuditCreated();

        // assert
        assertEquals("MY_DEVICE", actual.getDeviceID(), "Device Id is wrong.");
        assertEquals("MY_AGENT", actual.getAgentName(), "Agent Name is wrong.");
        assertEquals("MY_AGENT_VERSION", actual.getAgentVersion(), "Agent Version is wrong.");
    }

    @Test
    public void constructor_parsedDocumentKeepsAuditCreated() throws Exception {

        // arrange
        XJdfDocument template = new XJdfDocument("42", "Product");
        Header templateHeader = template.getAuditCreated();
        templateHeader.setDeviceID("OLD_DEVICE");
        templateHeader.setAgentName("OLD_AGENT");
        templateHeader.setAgentVersion("OLD_VERSION");
        byte[] xml = template.toXml();

        // act
        Header actual = new XJdfDocument(xml).getAuditCreated();

        // assert
        assertEquals("OLD_DEVICE", actual.getDeviceID(), "Device Id is wrong.");
        assertEquals("OLD_AGENT", actual.getAgentName(), "Agent Name is wrong.");
        assertEquals("OLD_VERSION", actual.getAgentVersion(), "Agent Version is wrong.");
    }

    @Test
    public void addGeneralId_1() throws XJdfInitException {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();

        // act
        xJdfDocument.addGeneralID(new GeneralID()
                .withIDUsage("USAGE")
                .withIDValue("VALUE")
        );

        // assert

        assertEquals("VALUE", xJdfDocument.getXJdf().getGeneralID().get(0).getIDValue(), "IDValue is wrong.");
        assertEquals("USAGE", xJdfDocument.getXJdf().getGeneralID().get(0).getIDUsage(), "IDUsage is wrong.");
    }

    @Test
    public void addGeneralId_2() throws XJdfInitException {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();

        // act
        xJdfDocument.addGeneralID(new GeneralID()
                .withIDUsage("3")
                .withIDValue("v")
        );
        xJdfDocument.addGeneralID(new GeneralID()
                .withIDUsage("1")
                .withIDValue("v")
        );
        xJdfDocument.addGeneralID(new GeneralID()
                .withIDUsage("2")
                .withIDValue("v")
        );

        // assert

        assertEquals("1", xJdfDocument.getXJdf().getGeneralID().get(0).getIDUsage(), "IDUsage is wrong.");
        assertEquals("2", xJdfDocument.getXJdf().getGeneralID().get(1).getIDUsage(), "IDUsage is wrong.");
        assertEquals("3", xJdfDocument.getXJdf().getGeneralID().get(2).getIDUsage(), "IDUsage is wrong.");
    }

    @Test
    public void addGeneralId_3() throws XJdfInitException {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();

        // act
        xJdfDocument.addGeneralID("USAGE", "VALUE");

        // assert

        assertEquals("VALUE", xJdfDocument.getXJdf().getGeneralID().get(0).getIDValue(), "IDValue is wrong.");
        assertEquals("USAGE", xJdfDocument.getXJdf().getGeneralID().get(0).getIDUsage(), "IDUsage is wrong.");
    }

    @Test
    public void addGeneralId_4() throws XJdfInitException {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();

        // act
        xJdfDocument.addGeneralID("USAGE", 5);

        // assert

        assertEquals("5", xJdfDocument.getXJdf().getGeneralID().get(0).getIDValue(), "IDValue is wrong.");
        assertEquals("USAGE", xJdfDocument.getXJdf().getGeneralID().get(0).getIDUsage(), "IDUsage is wrong.");
    }

    @Test
    public void getSpecificResource_Null() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument();

        // act
        RunList runList = xJdfDocument.getSpecificResource(RunList.class);

        // assert
        assertNull(runList, "RunList is not null.");
    }

    @Test
    public void getSpecificResource_3() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-3.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        NodeInfo nodeInfo = xJdfDocument.getSpecificResource("R3");

        // assert
        assertNotNull(nodeInfo, "NodeInfo is null.");
        assertEquals(1686689880845L, nodeInfo.getStart().toEpochMillis(), "Time is wrong.");
    }

    @Test
    public void getResource_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-3.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        Resource resource = xJdfDocument.getResource("R2");

        // assert
        assertNotNull(resource, "Result is null.");
        assertEquals("R2", resource.getID(), "ID is wrong.");
    }

    @Test
    public void getResource_2() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-3.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        Resource resource = xJdfDocument.getResource("R4");

        // assert

        assertNull(resource, "Resource is not null.");
    }

    @Test
    public void removeResourceSet_1() throws Exception {

        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        assertEquals(10, xJdfDocument.getXJdf().getResourceSet().size());
        assertNotNull(xJdfDocument.getSpecificResource(Layout.class), "Layout is missing.");

        // act
        ResourceSet layoutResourceSet = xJdfDocument.getResourceSet(Layout.class);
        boolean result = xJdfDocument.removeResourceSet(layoutResourceSet);

        // assert

        assertTrue(result, "Result is wrong.");
        assertEquals(9, xJdfDocument.getXJdf().getResourceSet().size());
        assertNull(xJdfDocument.getSpecificResource(Layout.class), "Layout is still there.");
    }

    @Test
    public void removeResourceSet_2() throws Exception {

        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        assertEquals(10, xJdfDocument.getXJdf().getResourceSet().size());
        assertNotNull(xJdfDocument.getSpecificResource(Layout.class), "Layout is missing.");

        // act
        boolean result = xJdfDocument.removeResourceSet(Layout.class, Usage.INPUT, null, (IntegerList) null);

        // assert

        assertTrue(result, "Result is wrong.");
        assertEquals(9, xJdfDocument.getXJdf().getResourceSet().size());
        assertNull(xJdfDocument.getSpecificResource(Layout.class), "Layout is still there.");
    }

    @Test
    public void removeResourceSet_3() throws Exception {

        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        assertEquals(10, xJdfDocument.getXJdf().getResourceSet().size());
        assertNotNull(xJdfDocument.getSpecificResource(Layout.class), "Layout is missing.");

        // act
        Throwable t = assertThrows(XJdfDocumentException.class, () ->
                xJdfDocument.removeResourceSet(Component.class, Usage.OUTPUT, null, (IntegerList) null)
        );

        // assert

        assertEquals("ResourceSet 'Component' is ambiguous.", t.getMessage(), "Error message is wrong.");
    }

    @Test
    public void removeResourceSet_4() throws Exception {

        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        assertEquals(10, xJdfDocument.getXJdf().getResourceSet().size());

        // act
        boolean result = xJdfDocument.removeResourceSet(Layout.class, Usage.OUTPUT, null, "Cutting");

        // assert

        assertFalse(result, "Removals return value is wrong.");
        assertEquals(10, xJdfDocument.getXJdf().getResourceSet().size());
    }

    @Test
    public void removeResourceSet_5() throws Exception {

        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        assertEquals(10, xJdfDocument.getXJdf().getResourceSet().size());

        // act
        boolean result = xJdfDocument.removeResourceSet(Component.class, Usage.OUTPUT, null, "Cutting");

        // assert

        assertTrue(result, "Removals return value is wrong.");
        assertEquals(9, xJdfDocument.getXJdf().getResourceSet().size());
    }

    @Test
    public void removeResourceSet_6() throws Exception {

        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        assertEquals(10, xJdfDocument.getXJdf().getResourceSet().size());

        // act
        boolean result = xJdfDocument.removeResourceSet(Layout.class);

        // assert

        assertTrue(result, "Removals return value is wrong.");
        assertEquals(9, xJdfDocument.getXJdf().getResourceSet().size());
    }

    @Test
    public void removeResourceSet_7() throws Exception {

        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        assertEquals(10, xJdfDocument.getXJdf().getResourceSet().size());
        assertNotNull(xJdfDocument.getSpecificResource(Layout.class), "Layout is missing.");

        // act
        Throwable t = assertThrows(XJdfDocumentException.class, () ->
                xJdfDocument.removeResourceSet(Component.class)
        );

        // assert

        assertEquals("ResourceSet 'Component' is ambiguous.", t.getMessage(), "Error message is wrong.");
    }

    @Test
    public void removeResource_1() throws Exception {

        byte[] xjdfBytes = TestResources.load("sheet.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        ResourceSet binderySignatureResourceSet = xJdfDocument.getResourceSet(BinderySignature.class);

        // act
        boolean result = xJdfDocument.removeResource(binderySignatureResourceSet, new Part().withBinderySignatureID("BS-1"));

        // assert

        assertTrue(result, "Removal return value is wrong.");
    }

    @Test
    public void removeResource_2() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        ResourceSet binderySignatureResourceSet = xJdfDocument.getResourceSet(BinderySignature.class);

        // act
        boolean result = xJdfDocument.removeResource(binderySignatureResourceSet, new Part().withBinderySignatureID("NOT_EXIST"));

        // assert

        assertFalse(result, "Removal return value is wrong.");
    }

    @Test
    public void getGeneralID_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        GeneralID generalID = xJdfDocument.getGeneralID("RATING_EFFICIENCY");

        // assert
        assertNotNull(generalID);
        assertEquals("0.94", generalID.getIDValue(), "IDValue is wrong");
    }

    @Test
    public void getGeneralID_2() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        GeneralID generalID = xJdfDocument.getGeneralID("NOT_EXIST");

        // assert
        assertNull(generalID);
    }

    @Test
    public void getGeneralID_3() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-3.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        Throwable t = assertThrows(IllegalArgumentException.class, () -> xJdfDocument.getGeneralID("RATING_EFFICIENCY"));

        // assert
        assertEquals("IDUsage 'RATING_EFFICIENCY' is not unique.", t.getMessage(), "Error message is wrong.");
    }

    @Test
    public void getGeneralID_4() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("TEST", "Product");
        xJdfDocument.addGeneralIDs(
                new GeneralID().withIDUsage("G_ID_1").withIDValue("20")
        );

        // act
        String result = xJdfDocument.getGeneralID("G_ID_1", String.class);

        // assert
        assertEquals("20", result, "Value is wrong.");
    }

    @Test
    public void getGeneralID_5() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("TEST", "Product");
        xJdfDocument.addGeneralIDs(
                new GeneralID().withIDUsage("G_ID_1").withIDValue("20")
        );

        // act
        int result = xJdfDocument.getGeneralID("G_ID_1", Integer.class);

        // assert
        assertEquals(20, result, "Value is wrong.");
    }

    @Test
    public void getGeneralID_6() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("TEST", "Product");
        xJdfDocument.addGeneralIDs(
                new GeneralID().withIDUsage("G_ID_1").withIDValue("20")
        );

        // act
        float result = xJdfDocument.getGeneralID("G_ID_1", Float.class);

        // assert
        assertEquals(20f, result, 0.0001, "Value is wrong.");
    }

    @Test
    public void getGeneralIDInvalidDateThrowsIllegalArgument() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("TEST", "Product");
        xJdfDocument.addGeneralIDs(
                new GeneralID().withIDUsage("G_ID_1").withIDValue("not a date")
        );

        // act
        assertThrows(IllegalArgumentException.class, () -> xJdfDocument.getGeneralID("G_ID_1", DateTime.class));
    }

    @Test
    public void getGeneralID_7() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("TEST", "Product");
        xJdfDocument.addGeneralIDs(
                new GeneralID().withIDUsage("G_ID_1").withIDValue("20")
        );

        // act
        Throwable t = assertThrows(UnsupportedOperationException.class, () -> xJdfDocument.getGeneralID("G_ID_1", Void.class));

        // assert
        assertEquals("Type 'Void' is not supported.", t.getMessage(), "Error message is wrong.");
    }

    @Test
    public void getGeneralID_8() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("TEST", "Product");
        xJdfDocument.addGeneralIDs(
                new GeneralID().withIDUsage("G_ID_1").withIDValue("20")
        );

        // act
        Object result = xJdfDocument.getGeneralID("XXX", Float.class);

        // assert
        assertNull(result, "Value is wrong.");
    }

    @Test
    public void getGeneralID_9() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("TEST", "Product");
        xJdfDocument.addGeneralIDs(
                new GeneralID().withIDUsage("G_ID_1").withIDValue("2012-03-04T13:20:40.123+03:00")
        );

        // act
        DateTime result = xJdfDocument.getGeneralID("G_ID_1", DateTime.class);

        // assert
        assertEquals(1330856440123L, result.toEpochMillis(), "Value is wrong.");
    }

    @Test
    public void removeGeneralID_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        GeneralID generalID = xJdfDocument.getGeneralID("RATING_EFFICIENCY");

        // act
        boolean result = xJdfDocument.removeGeneralID(generalID);

        // assert
        assertTrue(result, "Return value remove is wrong.");
        assertNull(xJdfDocument.getGeneralID("RATING_EFFICIENCY"));
    }

    @Test
    public void removeGeneralID_2() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        GeneralID generalID = new GeneralID().withIDUsage("RATING_EFFICIENCY");

        // act
        boolean result = xJdfDocument.removeGeneralID(generalID);

        // assert
        assertFalse(result, "Return value remove is wrong.");
        assertNotNull(xJdfDocument.getGeneralID("RATING_EFFICIENCY"));
    }

    @Test
    public void removeGeneralID_3() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        boolean result = xJdfDocument.removeGeneralID("RATING_EFFICIENCY");

        // assert
        assertTrue(result, "Return value remove is wrong.");
        assertNull(xJdfDocument.getGeneralID("RATING_EFFICIENCY"));
    }

    @Test
    public void removeGeneralID_4() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        boolean result = xJdfDocument.removeGeneralID("NOT_EXIST");

        // assert
        assertFalse(result, "Return value remove is wrong.");
        assertNotNull(xJdfDocument.getGeneralID("RATING_EFFICIENCY"));
    }

    @Test
    public void getParts_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        ResourceSet resourceSet = xJdfDocument.getResourceSet(Component.class, Usage.OUTPUT, null, "Cutting");

        // act
        List<Part> parts = xJdfDocument.getParts(resourceSet);

        // assert
        assertNotNull(parts, "Return is null.");
        assertEquals(2, parts.size(), "Number of parts is wrong.");

        assertEquals("09b5d583-3e1d-450d-927a-3b1a2dba53b7", parts.get(0).getBinderySignatureID(),"BS-ID 1 is wrong.");
        assertEquals("29b5d583-3e1d-450d-927a-3b1a2dba53b7", parts.get(1).getBinderySignatureID(),"BS-ID 2 is wrong.");
    }

    @Test
    public void getParts_2() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        ResourceSet resourceSet = xJdfDocument.getResourceSet(Media.class);

        // act
        List<Part> parts = xJdfDocument.getParts(resourceSet);

        // assert
        assertNotNull(parts, "Return is null.");
        assertEquals(1, parts.size(), "Number of parts is wrong.");

        assertNull(parts.get(0),"BS-ID 1 is wrong.");
    }

    @Test
    public void getParts_3() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        List<Part> parts = xJdfDocument.getParts(Component.class, Usage.OUTPUT, null, "Cutting");

        // assert
        assertNotNull(parts, "Return is null.");
        assertEquals(2, parts.size(), "Number of parts is wrong.");

        assertEquals("09b5d583-3e1d-450d-927a-3b1a2dba53b7", parts.get(0).getBinderySignatureID(),"BS-ID 1 is wrong.");
        assertEquals("29b5d583-3e1d-450d-927a-3b1a2dba53b7", parts.get(1).getBinderySignatureID(),"BS-ID 2 is wrong.");
    }

    @Test
    public void getParts_4() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        List<Part> parts = xJdfDocument.getParts(Media.class);

        // assert
        assertNotNull(parts, "Return is null.");
        assertEquals(1, parts.size(), "Number of parts is wrong.");

        assertNull(parts.get(0),"BS-ID 1 is wrong.");
    }

    @Test
    public void getPartAmount_0() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        Resource resource = xJdfDocument.getResource(ColorantControl.class);

        // act
        PartAmount partAmount = xJdfDocument.getPartAmount(resource);

        // assert
        assertNull(partAmount, "PartAmount is NOT null.");
    }

    @Test
    public void getPartAmount_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        ResourceSet componentResourceSet = xJdfDocument.getResourceSet(Component.class, Usage.OUTPUT, null, "Cutting");
        Resource resource = xJdfDocument.getResource(componentResourceSet, new Part().withBinderySignatureID("09b5d583-3e1d-450d-927a-3b1a2dba53b7"));

        // act
        PartAmount partAmount = xJdfDocument.getPartAmount(resource);

        // assert
        assertNotNull(partAmount, "PartAmount is null.");
        assertEquals(5000.0f, partAmount.getAmount(), "Amount is null.");
    }

    @Test
    public void getPartAmount_2() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        Resource resource = xJdfDocument.getResource(Component.class);

        // act
        PartAmount partAmount = xJdfDocument.getPartAmount(resource);

        // assert
        assertNotNull(partAmount, "PartAmount is null.");
        assertEquals(556, partAmount.getAmount(), "Amount is null.");
    }

    @Test
    public void getPartAmount_3() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-2.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        ResourceSet componentResourceSet = xJdfDocument.getResourceSet(Component.class, Usage.OUTPUT, null, "Cutting");

        // act
        PartAmount partAmount = xJdfDocument.getPartAmount(componentResourceSet, new Part().withBinderySignatureID("09b5d583-3e1d-450d-927a-3b1a2dba53b7"));

        // assert
        assertNotNull(partAmount, "PartAmount is null.");
        assertEquals(5000.0f, partAmount.getAmount(), "Amount is null.");
    }

    @Test
    public void getPartAmount_4() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        PartAmount partAmount = xJdfDocument.getPartAmount(Component.class);

        // assert
        assertNotNull(partAmount, "PartAmount is null.");
        assertEquals(556.0f, partAmount.getAmount(), "Amount is null.");
    }

    @Test
    public void getPartAmount_5() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-4.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        Throwable t = assertThrows(XJdfDocumentException.class, () -> xJdfDocument.getPartAmount(ColorantControl.class));

        // assert
        assertEquals("PartAmount in selected resource is ambiguous.", t.getMessage(), "Message is wrong.");
    }

    @Test
    public void getCuttingParams_ProcessUsage_1() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-5.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        CuttingParams cuttingParams = xJdfDocument.getSpecificResource(CuttingParams.class, Usage.INPUT, "CIP3", (IntegerList) null);

        // assert
        assertNotNull(cuttingParams, "CuttingParams is null.");
        assertEquals("https://assets.ven.vpsvc.com/v1/asset/orca/sheet/SH-LHQ0-L03U/SH-LHQ0-L03U.ppf", cuttingParams.getFileSpec().getURL().toString(), "URL is wrong.");
    }

    @Test
    public void getCuttingParams_ProcessUsage_2() throws Exception {

        // arrange
        byte[] xjdfBytes = TestResources.load("sheet-5.xjdf");
        XJdfDocument xJdfDocument = new XJdfDocument(xjdfBytes);

        // act
        CuttingParams cuttingParams = xJdfDocument.getSpecificResource(CuttingParams.class, Usage.INPUT, null, (IntegerList) null);

        // assert
        assertNotNull(cuttingParams, "CuttingParams is null.");
        assertEquals("Left", cuttingParams.getSheetLay().value(), "SheetLay is wrong.");
    }

    @Test
    public void insertProcessAt_1() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("MY_JOB_ID", "ConventionalPrinting", "Cutting", "Delivery");

        ResourceSet conventionalPrintingParamsSet = xJdfDocument.addResourceSet(ConventionalPrintingParams.class, Usage.INPUT, null, "ConventionalPrinting");
        xJdfDocument.addSpecificResource(conventionalPrintingParamsSet, new ConventionalPrintingParams().withWorkStyle(WorkStyle.PERFECTING));

        ResourceSet deliveryParamsSet = xJdfDocument.addResourceSet(DeliveryParams.class, Usage.INPUT, null, "Delivery");
        xJdfDocument.addSpecificResource(deliveryParamsSet, new DeliveryParams().withMethod("BestWay"));

        // act
        xJdfDocument.insertProcessAt("Folding", 2);

        // assert

        assertEquals(List.of("ConventionalPrinting", "Cutting", "Folding", "Delivery"), xJdfDocument.getCombinedProcess(), "Combined Process is wrong.");

        ConventionalPrintingParams conventionalPrintingParams = xJdfDocument.getSpecificResource(ConventionalPrintingParams.class, Usage.INPUT, null, "ConventionalPrinting");
        assertNotNull(conventionalPrintingParams, "ConventionalPrintingParams is null.");
        assertEquals(WorkStyle.PERFECTING, conventionalPrintingParams.getWorkStyle(), "WorkStyle is wrong.");

        DeliveryParams deliveryParams = xJdfDocument.getSpecificResource(DeliveryParams.class, Usage.INPUT, null, "Delivery");
        assertNotNull(deliveryParams, "DeliveryParams is null.");
        assertEquals("BestWay", deliveryParams.getMethod(), "Method is wrong.");
    }

    @Test
    public void insertProcessAt_2() throws Exception {

        // arrange
        XJdfDocument xJdfDocument = new XJdfDocument("MY_JOB_ID", "ConventionalPrinting", "Cutting", "Delivery");

        ResourceSet conventionalPrintingParamsSet = xJdfDocument.addResourceSet(ConventionalPrintingParams.class, Usage.INPUT, null, "ConventionalPrinting");
        xJdfDocument.addSpecificResource(conventionalPrintingParamsSet, new ConventionalPrintingParams().withWorkStyle(WorkStyle.PERFECTING));

        ResourceSet deliveryParamsSet = xJdfDocument.addResourceSet(DeliveryParams.class, Usage.INPUT, null, "Delivery");
        xJdfDocument.addSpecificResource(deliveryParamsSet, new DeliveryParams().withMethod("BestWay"));

        // act
        xJdfDocument.insertProcessAt("Preflight", 0);

        // assert

        assertEquals(List.of("Preflight", "ConventionalPrinting", "Cutting", "Delivery"), xJdfDocument.getCombinedProcess(), "Combined Process is wrong.");

        ConventionalPrintingParams conventionalPrintingParams = xJdfDocument.getSpecificResource(ConventionalPrintingParams.class, Usage.INPUT, null, "ConventionalPrinting");
        assertNotNull(conventionalPrintingParams, "ConventionalPrintingParams is null.");
        assertEquals(WorkStyle.PERFECTING, conventionalPrintingParams.getWorkStyle(), "WorkStyle is wrong.");

        DeliveryParams deliveryParams = xJdfDocument.getSpecificResource(DeliveryParams.class, Usage.INPUT, null, "Delivery");
        assertNotNull(deliveryParams, "DeliveryParams is null.");
        assertEquals("BestWay", deliveryParams.getMethod(), "Method is wrong.");
    }
}