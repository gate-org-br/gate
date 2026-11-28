package gate.adapter.jsonConverter;

import gate.lang.json.JsonElement;
import gate.type.mime.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MimeMailJsonConverterTest
{
	@Test
	public void shouldRestoreQueuedMail() throws Exception
	{
		var content = MimeList.of().add(MimeText.of("Olá, redefina sua senha"))
				.add(MimeList.of().add(MimeTextFile.of("conteúdo", "ação.txt")))
				.add(MimeDataFile.of(new byte[]{0, 1, -1}, "data.bin"))
				.add(MimeData.of(new byte[]{3, 4}));
		var mail = MimeMail.builder().subject("Reset password").content(content)
				.priority(MimeMail.Priority.HIGH).headers("X-Test", "one").headers("X-Test", "two").build();
		var json = JsonConverter.toJson(mail);
		MimeMail<?> restored = JsonConverter.fromJson(MimeMail.class, JsonElement.parse(json.toString()));
		assertEquals(mail.getSubject(), restored.getSubject());
		assertEquals(mail.getPriority(), restored.getPriority());
		assertEquals(mail.getHeaders(), restored.getHeaders());
		var items = ((MimeList) restored.getContent()).iterator();
		assertEquals("Olá, redefina sua senha", ((MimeText) items.next()).getText());
		var attachment = (MimeTextFile) ((MimeList) items.next()).iterator().next();
		assertEquals("ação.txt", attachment.getName());
		assertEquals("conteúdo", attachment.getText());
		assertArrayEquals(new byte[]{0, 1, -1}, ((MimeDataFile) items.next()).getData());
		assertArrayEquals(new byte[]{3, 4}, ((MimeData) items.next()).getData());
		assertEquals(json, JsonConverter.toJson(restored));
	}

	@Test
	public void shouldRestoreSimpleMail()
	{
		var mail = MimeMail.builder().subject("Reset").content(MimeText.of("link")).build();
		MimeMail<?> restored = JsonConverter.fromJson(MimeMail.class, JsonConverter.toJson(mail));
		assertEquals("link", ((MimeText) restored.getContent()).getText());
		assertEquals(MimeMail.Priority.NORMAL, restored.getPriority());
		assertTrue(restored.getHeaders().isEmpty());
		assertNull(JsonConverter.fromJson(MimeMail.class, null));
	}
}
