package com.smarthire.dto.response;

/**
 * Response DTO containing aggregated recruitment statistics for a recruiter's dashboard.
 */
public class RecruiterStatsResponse {

    private long totalJobsPosted;
    private long openJobs;
    private long totalApplications;
    private long shortlistedApplications;
    private long scheduledInterviews;
    private long selectedCandidates;

    public RecruiterStatsResponse() {
    }

    public RecruiterStatsResponse(
            long totalJobsPosted,
            long openJobs,
            long totalApplications,
            long shortlistedApplications,
            long scheduledInterviews,
            long selectedCandidates) {
        this.totalJobsPosted = totalJobsPosted;
        this.openJobs = openJobs;
        this.totalApplications = totalApplications;
        this.shortlistedApplications = shortlistedApplications;
        this.scheduledInterviews = scheduledInterviews;
        this.selectedCandidates = selectedCandidates;
    }

    public long getTotalJobsPosted() {
        return totalJobsPosted;
    }

    public void setTotalJobsPosted(long totalJobsPosted) {
        this.totalJobsPosted = totalJobsPosted;
    }

    public long getOpenJobs() {
        return openJobs;
    }

    public void setOpenJobs(long openJobs) {
        this.openJobs = openJobs;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public long getShortlistedApplications() {
        return shortlistedApplications;
    }

    public void setShortlistedApplications(long shortlistedApplications) {
        this.shortlistedApplications = shortlistedApplications;
    }

    public long getScheduledInterviews() {
        return scheduledInterviews;
    }

    public void setScheduledInterviews(long scheduledInterviews) {
        this.scheduledInterviews = scheduledInterviews;
    }

    public long getSelectedCandidates() {
        return selectedCandidates;
    }

    public void setSelectedCandidates(long selectedCandidates) {
        this.selectedCandidates = selectedCandidates;
    }
}
