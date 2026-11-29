package com.gerardnantel.grpc.message;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

/**
 * Verifies the resolved Java type equality contract for message metadata.
 */
public class MessageMetadataTest {
    @Test
    public void equalWhenResolvedTypesMatchDespiteDifferentTypeUrls() {
        MessageMetadata metadataWithFirstTypeUrl = new MessageMetadata(String.class, String.class, "first");
        MessageMetadata metadataWithSecondTypeUrl = new MessageMetadata(String.class, String.class, "second");

        assertEquals(metadataWithFirstTypeUrl, metadataWithSecondTypeUrl);
        assertEquals(metadataWithFirstTypeUrl.hashCode(), metadataWithSecondTypeUrl.hashCode());
    }

    @Test
    public void notEqualWhenResolvedTypesDiffer() {
        MessageMetadata stringMetadata = new MessageMetadata(String.class, String.class, "type");
        MessageMetadata integerMetadata = new MessageMetadata(Integer.class, Integer.class, "type");

        assertNotEquals(stringMetadata, integerMetadata);
    }
}
