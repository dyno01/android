import java.util.*;
import javax.tools.*;
import com.sun.source.util.JavacTask;
public class ParseJava {
 public static void main(String[] args) throws Exception {JavaCompiler c=ToolProvider.getSystemJavaCompiler();DiagnosticCollector<JavaFileObject> dc=new DiagnosticCollector<>();try(StandardJavaFileManager fm=c.getStandardFileManager(dc,null,null)){JavacTask t=(JavacTask)c.getTask(null,fm,dc,List.of("-proc:none"),null,fm.getJavaFileObjects(args));t.parse();}for(var d:dc.getDiagnostics()){System.err.println(d);if(d.getKind()==Diagnostic.Kind.ERROR)System.exit(1);}System.out.println("Java syntax parsed successfully");}
}
