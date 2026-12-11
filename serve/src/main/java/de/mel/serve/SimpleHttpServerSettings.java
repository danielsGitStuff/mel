package de.mel.serve;

public class SimpleHttpServerSettings {

    private final Integer portHttp;
    private final Integer portHttps;

    public SimpleHttpServerSettings(Integer portHttp, Integer portHttps) {
        this.portHttp = portHttp;
        this.portHttps = portHttps;
    }

    public Integer getPortHttp() {
        return portHttp;
    }

    public Integer getPortHttps() {
        return portHttps;
    }
}
