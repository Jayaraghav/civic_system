package com.visioners.civic.complaint.service;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.stereotype.Service;

import com.visioners.civic.complaint.dto.usercomplaintdtos.LuceneMatchResult;
import com.visioners.civic.complaint.entity.Complaint;
@Service
public class LuceneComplaintIndexService {

    private final Analyzer analyzer = new StandardAnalyzer();
    private final Directory directory;

    public LuceneComplaintIndexService() throws IOException {
        this.directory = FSDirectory.open(Paths.get("lucene-index"));
    }

    // ✅ INDEX NEW COMPLAINT
    public synchronized void indexComplaint(Complaint complaint) {
        try {
            IndexWriterConfig config = new IndexWriterConfig(analyzer);
            try (IndexWriter writer = new IndexWriter(directory, config)) {

                Document doc = new Document();
                doc.add(new StringField("complaintId",
                        complaint.getComplaintId(), Field.Store.YES));
                doc.add(new TextField("description",
                        complaint.getDescription(), Field.Store.YES));

                writer.addDocument(doc);
            }
        } catch (Exception e) {
            throw new RuntimeException("Lucene indexing failed", e);
        }
    }

    // ✅ SEARCH TOP-K
    public List<LuceneMatchResult> searchSimilar(String inputText, int topK) {

        try (DirectoryReader reader = DirectoryReader.open(directory)) {

            IndexSearcher searcher = new IndexSearcher(reader);
            QueryParser parser =
                    new QueryParser("description", analyzer);

            Query query = parser.parse(inputText);
            TopDocs results = searcher.search(query, topK);

            List<LuceneMatchResult> matches = new ArrayList<>();

            for (ScoreDoc doc : results.scoreDocs) {
                Document d = searcher.doc(doc.doc);
                matches.add(new LuceneMatchResult(
                        d.get("complaintId"),
                        d.get("description"),
                        doc.score
                ));
            }

            return matches;

        } catch (Exception e) {
            return List.of(); // Safe fallback
        }
    }
}
