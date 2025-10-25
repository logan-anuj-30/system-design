package DesignPattern.Structure.adapter;

import java.io.InputStream;


interface Upload {
    boolean uploadFile(InputStream is);
}

class GoogleUpload implements Upload {
    @Override
    public boolean uploadFile(InputStream is) {
        return false;
    }
    // override
}

class AwsUpload {
    boolean pushToS3(InputStream is) {
        return false;
    }
}


class AwsAdapter implements Upload {
    AwsUpload aws;

    AwsAdapter(AwsUpload aws) {
        this.aws = aws;
    }

    @Override
    public boolean uploadFile(InputStream is) {
        aws.pushToS3(is);
        return false;
    }
}

