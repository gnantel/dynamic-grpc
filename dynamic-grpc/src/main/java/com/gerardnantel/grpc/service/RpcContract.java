package com.gerardnantel.grpc.service;

import io.grpc.MethodDescriptor;
import java.util.Map;

/**
 * Associates each Java RPC with its wire descriptor. Request and response types can differ across methods of one service.
 */
record RpcContract(String name, Map<MethodMetadata, MethodDescriptor<?, ?>> methods) {
}
