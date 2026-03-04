package ai.tech5.digitalid.models;

public class MatchResponse {

    private Float matchScore;

    private String faceImageFileName;

    private String demographics;

    public String getDemographics() {
        return demographics;
    }

    public void setDemographics(String demographics) {
        this.demographics = demographics;
    }

    public Float getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(Float matchScore) {
        this.matchScore = matchScore;
    }

    public String getFaceImageFileName() {
        return faceImageFileName;
    }

    public void setFaceImageFileName(String faceImageFileName) {
        this.faceImageFileName = faceImageFileName;
    }
}
