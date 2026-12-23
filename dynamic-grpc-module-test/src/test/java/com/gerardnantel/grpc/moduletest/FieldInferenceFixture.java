package com.gerardnantel.grpc.moduletest;

import com.gerardnantel.grpc.GrpcMethod;
import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.ProtoField;
import com.gerardnantel.grpc.ProtoMessage;
import com.google.protobuf.UnknownFieldSet;
import io.grpc.stub.StreamObserver;

/** Mixes explicit and implicit field numbers in a message whose declaration order differs from wire order. */
final class FieldInferenceFixture {
    private FieldInferenceFixture() {
    }

    @GrpcService(name = "test.ProfileService")
    static class ProfileService {
        @GrpcMethod
        public void echo(Profile request, StreamObserver<Profile> responses) {
            responses.onNext(request);
            responses.onCompleted();
        }
    }

    @ProtoMessage(url = "test.Profile")
    public static class Profile {
        String displayName;
        Details details;
        @ProtoField(7)
        int count;
        @ProtoField(13)
        int previousCount;
        UnknownFieldSet unmapped;
        transient String localState = "local";
        static final String CATEGORY = "profile";
    }

    @ProtoMessage(url = "test.Details")
    public static class Details {
        String postal_code;
        String addressLine2Label;
        String address_line3text;
        String version42Name;
    }
}
