package com.pfla.pfla_mod;

import java.util.List;

public class LiveChatResponse {
	List<LiveChatItem> items;
	int pollingIntervalMillis;
	String nextPageToken;
}

class LiveChatItem {
	Snippet snippet;
	AuthorDetails authorDetails;
}

class Snippet {
	String publishedAt;
	String displayMessage;
}

class AuthorDetails {
	String displayName;
}
