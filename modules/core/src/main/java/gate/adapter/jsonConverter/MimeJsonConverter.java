package gate.adapter.jsonConverter;

import gate.error.ConversionException;
import gate.lang.contentType.ContentType;
import gate.lang.dataurl.DataURL;
import gate.lang.json.*;
import gate.type.mime.*;

import java.lang.reflect.Type;
import java.text.ParseException;

public class MimeJsonConverter implements JsonConverter
{
	@Override
	public Object ofJson(Type genericType, JsonElement element)
	{
		if (element == null || element instanceof JsonNull)
			return null;
		if (element instanceof JsonObject json)
		{
			MimeList list = MimeList.of(ContentType.valueOf(JsonConverter.fromJson(String.class, json.get("contentType"))));
			for (JsonElement item : (JsonArray) json.get("list"))
				list.add(JsonConverter.<Mime>fromJson(Mime.class, item));
			return list;
		}
		if (!(element instanceof JsonString string))
			throw new ConversionException("Expected a MIME data URL or multipart object");
		try
		{
			DataURL url = DataURL.valueOf(string.unwrap());
			boolean file = url.getParameters().containsKey("filename");
			boolean text = url.getParameters().containsKey("charset") || !url.isBase64();
			if (text)
				return file ? MimeTextFile.valueOf(string.unwrap()) : MimeText.valueOf(string.unwrap());
			return file ? MimeDataFile.valueOf(string.unwrap()) : MimeData.parse(string.unwrap());
		} catch (ParseException ex)
		{
			throw new ConversionException("Invalid MIME data URL", ex);
		}
	}

	@Override
	public JsonElement toJson(Class<?> type, Object object)
	{
		if (object == null)
			return null;
		if (object instanceof MimeList list)
		{
			JsonArray items = new JsonArray();
			list.forEach(item -> items.add(JsonConverter.toJson(item)));
			JsonObject json = new JsonObject();
			json.put("contentType", JsonElement.wrap(list.getContentType().toString()));
			json.put("list", items);
			return json;
		}
		return JsonElement.wrap(object.toString());
	}
}
