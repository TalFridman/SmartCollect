package demo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(
	path = {"/demo"},
	version = "1.0+")
public class DemoController {
	@GetMapping(
		produces = {MediaType.APPLICATION_JSON_VALUE})
	public DemoBoundary[] getAll() {
		List<DemoBoundary> list = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			DemoBoundary demo = new DemoBoundary();
			demo.setId("" + (i + 1));
			demo.setMessage("Demo #" + (i + 1));
			
			list.add(demo);
		}

		return list
			.toArray(new DemoBoundary[0]);
	}
}
