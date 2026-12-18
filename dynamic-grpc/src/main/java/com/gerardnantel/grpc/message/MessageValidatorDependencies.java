package com.gerardnantel.grpc.message;

/**
 * Holds immutable collaborators shared by per-message schema validators.
 */
record MessageValidatorDependencies(
        MessageMetadataRegistry metadataRegistry,
        AnySchemaValidator anyValidator,
        MessageFieldSchemaValidator fieldValidator
) {
}
