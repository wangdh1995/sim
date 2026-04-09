package com.shforegoer.sim.service;

public class SimulationException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private String errCause;

    public SimulationException(String errCause) {
        this.errCause = errCause;
    }

    /**
     * @return the errCause
     */
    public String getErrCause() {
        return errCause;
    }
}
