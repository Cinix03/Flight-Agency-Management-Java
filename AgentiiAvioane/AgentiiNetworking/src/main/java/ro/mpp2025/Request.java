package ro.mpp2025;

import java.io.Serializable;

public class Request implements Serializable {
    private RequestType type;
    private Object data;

    private Request(){

    }

    public RequestType getType() {
        return type;
    }

    public Object getData() {
        return data;
    }

    @Override
    public String toString() {
        return "Type: " + type + " Data: " + data;
    }

    public static class Builder {
        private Request request = new Request();
        public Builder type(RequestType type) {
            request.type(type);
            return this;
        }
        public Builder data(Object data) {
            request.data(data);
            return this;
        }
        public Request build() { return this.request; }
    }

    private void data(Object data) {
        this.data = data;
    }

    private void type(RequestType type) {
        this.type = type;
    }
}
