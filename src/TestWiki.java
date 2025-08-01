package com;
import net.sourceforge.jwbf.mediawiki.bots.*;
import net.sourceforge.jwbf.core.contentRep.*;
public class TestWiki {
    private MediaWikiBot wikiBot;
    private String user = "";
    private String password = "";
    private String wikiUrl = "";
    public TestWiki(){
        user = "wiki.bot";
        password = "letmeinwiki";
        wikiUrl = "https://rdserver.raritan.com/";
        wikiBot = new MediaWikiBot(wikiUrl);
        wikiBot.login(user, password);
    }
    public TestWiki(String u, String p, String url){
        user = u;
        password = p;
        wikiUrl = url;
        wikiBot = new MediaWikiBot(wikiUrl);
        wikiBot.login(user, password);
    }
    public String getWikiArticle(String articleName) {
        String articleText = "";
        try {
                if (!wikiBot.isLoggedIn()) wikiBot.login(user, password);
                Article article = wikiBot.getArticle(articleName);
                articleText = article.getText();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return articleText;
    }

    public void updateWiki(String articleName, String text) {
        try {
            if (!wikiBot.isLoggedIn()) wikiBot.login(user, password);
            Article article = wikiBot.getArticle(articleName);
            //String oldText = article.getText();
            //if (!text.equals(oldText)){
            article.setText(text);
            article.save();
            //}
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
