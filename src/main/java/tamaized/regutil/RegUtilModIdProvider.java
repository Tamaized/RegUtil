package tamaized.regutil;

import org.jspecify.annotations.Nullable;
import tamaized.beanification.Component;

import java.util.Optional;

@Component
public class RegUtilModIdProvider {

	@Nullable
	private String modId;

	public void setModId(String modId) {
		this.modId = modId;
	}

	public Optional<String> getModId() {
		return Optional.ofNullable(modId);
	}

}
