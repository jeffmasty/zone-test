package judahzone.daw;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


/**
 * Handles zip file for the DAW project, including presets and devices.
 *
 *
 * input: zone live data (model)
 * output: zip file
 *
 *
 *  output (zip file) will be read back in to populate model,
 *
 * read:   xml, files.
 *
 *
 * for review, the xml file structure is:
 * project (sequeuence)
 * 		Application
 * 		Transport
 * 		Structure
 * 		Arrangement
 * 		Scenes
 *
 */
public class Zipper {


	public void read(File f) {
		// TODO read zip file, extract xml and files, populate model
	}

	public void write() {
		try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream("archive.zip"))) {
		    // Add a file entry
		    ZipEntry entry = new ZipEntry("path/inside/zip/filename.txt");
		    zos.putNextEntry(entry);

		    // Write file content
		    Files.copy(Paths.get("source.txt"), zos);
		    zos.closeEntry();

		    // Add another entry
//		    ZipEntry entry2 = new ZipEntry("another/file.dat");
//		    zos.putNextEntry(entry2);
//		    zos.write(someByteArray);
//		    zos.closeEntry();
		} catch (IOException e) {
// 			RTLogger.warn(this, e);
		}
	}

}
