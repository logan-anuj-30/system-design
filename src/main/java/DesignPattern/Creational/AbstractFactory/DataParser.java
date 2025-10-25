package DesignPattern.Creational.AbstractFactory;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;


class Underlier {
}

class Fitting {
    int id;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}

public interface DataParser {
    List<Underlier> underliers(InputStream inputStream);
}

abstract class MarkitDataParser implements DataParser {
}

class VolFitParser extends MarkitDataParser {

    @Override
    public List<Underlier> underliers(InputStream inputStream) {
        return Collections.emptyList();
    }
}

class VoVParser extends MarkitDataParser {

    @Override
    public List<Underlier> underliers(InputStream inputStream) {
        return Collections.emptyList();
    }
}

abstract class SkylightDataParser implements DataParser {
}

class OneVolParser extends SkylightDataParser {

    @Override
    public List<Underlier> underliers(InputStream inputStream) {
        return Collections.emptyList();
    }
}

class DivFitParser extends SkylightDataParser {

    @Override
    public List<Underlier> underliers(InputStream inputStream) {
        return Collections.emptyList();
    }
}

interface DataSource {
    DataParser getDataParser(Fitting fitting);
}

class MarkitDataParserFactory implements DataSource {

    @Override
    public DataParser getDataParser(Fitting fitting) {
        switch (fitting.id) {
            case 1:
                return new VolFitParser();
            case 2:
                return new VoVParser();
            default:
                throw new RuntimeException("");
        }
    }
}


class SkylightDataParserFactory implements DataSource {
    @Override
    public DataParser getDataParser(Fitting fitting) {
        switch (fitting.id) {
            case 1:
                return new DivFitParser();
            case 2:
                return new OneVolParser();
            default:
                throw new RuntimeException("");
        }
    }
}

class DataSourceFactory {
    public static DataSource getDataSource(String source) {
        switch (source) {
            case "markit":
                return new MarkitDataParserFactory();
            case "skylight":
                return new SkylightDataParserFactory();
            default:
                throw new RuntimeException("");
        }
    }
}

class Main {
    public static void main(String[] args) throws FileNotFoundException {
        DataSource dataSource = DataSourceFactory.getDataSource("markit");
        DataParser dataParser = dataSource.getDataParser(new Fitting());
        dataParser.underliers(new FileInputStream(""));
    }
}

