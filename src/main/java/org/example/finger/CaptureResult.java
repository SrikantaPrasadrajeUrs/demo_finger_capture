package org.example.finger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class CaptureResult {
    /**
     * The Base 64 image fullView.
     */
    public String fullView;
    /**
     * The Base 64 data file.
     */
    public String base64DataFile;

    /**
     * The Base 64 data image of face (thumbnail).
     */
    public String face;

    /**
     * contains capture related info
     */

    public String captureInformation;

    /**
     * Constructor 1: Only capture information
     */
    public CaptureResult(String captureInformation) {
        this.captureInformation = captureInformation;
    }

    /**
     * Constructor 3: Only the base64 data file
     * (we chain it to the full constructor to avoid duplicate signature)
     */
    public CaptureResult(String base64DataFile, boolean onlyDataFile) {
        this(base64DataFile, null, null);
    }
    /**
     * Constructor with no data
     */

    /**
     * Instantiates a new Capture result.
     *
     * @param base64DataFile the base 64 data file
     * @param fullView    the base 64 image
     * @param face
     */
    CaptureResult(String base64DataFile, String fullView, String face){
        this.base64DataFile = base64DataFile;
        this.fullView = fullView;
        this.face = face;
    }
    /**
     * To json string.
     *
     * @return the string
     */
    public String toJson() throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(this);
    }
}
