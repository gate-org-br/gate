package gate.adapter.jsonConverter;

import gate.lang.json.*;
import gate.type.mime.Mime;
import gate.type.mime.MimeMail;

import java.lang.reflect.Type;

public class MimeMailJsonConverter implements JsonConverter
{
	@Override
	public Object ofJson(Type genericType, JsonElement element)
	{
		if (element == null || element instanceof JsonNull)
			return null;
		JsonObject json = (JsonObject) element;
		var builder = MimeMail.builder()
				.subject(JsonConverter.fromJson(String.class, json.get("subject")))
				.content(JsonConverter.fromJson(Mime.class, json.get("content")));
		if (json.get("priority") != null)
			builder.priority(JsonConverter.fromJson(MimeMail.Priority.class, json.get("priority")));
		if (json.get("headers") instanceof JsonObject headers)
			headers.forEach((name, values) -> ((JsonArray) values).forEach(value ->
					builder.headers(name, JsonConverter.fromJson(String.class, value))));
		return builder.build();
	}

	@Override
	public JsonElement toJson(Class<?> type, Object object)
	{
		if (object == null)
			return null;
		MimeMail<?> mail = (MimeMail<?>) object;
		JsonObject json = new JsonObject();
		json.put("subject", JsonConverter.toJson(mail.getSubject()));
		json.put("priority", JsonConverter.toJson(mail.getPriority()));
		json.put("content", JsonConverter.toJson(mail.getContent()));
		json.put("headers", JsonConverter.toJson(mail.getHeaders()));
		return json;
	}
}
