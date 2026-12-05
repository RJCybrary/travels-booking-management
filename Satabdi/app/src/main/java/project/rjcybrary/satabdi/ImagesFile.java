package project.rjcybrary.satabdi;

import java.io.Serializable;

public class ImagesFile implements Serializable {
    private String file_path;
    private String file_name;
    private String imageUri;
    private boolean addMore;

    public ImagesFile(String file_path, String file_name, String imageUri, boolean addMore) {
        this.file_path = file_path;
        this.file_name = file_name;
        this.imageUri = imageUri;
        this.addMore = addMore;
    }

    public ImagesFile(String file_path) {
        this.file_path = file_path;
    }


    public String getFile_path() {
        return file_path;
    }

    public void setFile_path(String file_path) {
        this.file_path = file_path;
    }

    public String getFile_name() {
        return file_name;
    }

    public void setFile_name(String file_name) {
        this.file_name = file_name;
    }

    public boolean isAddMore() {
        return addMore;
    }

    public void setAddMore(boolean addMore) {
        this.addMore = addMore;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }
}
