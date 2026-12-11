<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="html" encoding="UTF-8" />
  <xsl:template match="/">
    <html lang="en">
      <head>
        <meta charset="UTF-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
        <title><xsl:value-of select="/rss/channel/title" /></title>
        <style>
          body { background:#0A0B0D; color:#EDEDEA; font-family:system-ui,-apple-system,sans-serif; max-width:760px; margin:0 auto; padding:48px 24px; line-height:1.6; }
          .mono { font-family:monospace; font-size:13px; color:#8E9096; text-transform:uppercase; letter-spacing:0.08em; }
          h1 { font-size:32px; font-weight:600; margin:8px 0 12px; }
          .item { background:#141519; border:1px solid #26282E; border-radius:8px; padding:18px; margin-top:14px; }
          a { color:#D4FF3A; text-decoration:none; font-weight:500; }
        </style>
      </head>
      <body>
        <div class="mono">GITRATE · RSS FEED</div>
        <h1><xsl:value-of select="/rss/channel/title" /></h1>
        <p style="color:#8E9096;"><xsl:value-of select="/rss/channel/description" /></p>
        <xsl:for-each select="/rss/channel/item">
          <div class="item">
            <a href="{link}" target="_blank"><xsl:value-of select="title" /></a>
            <div class="mono" style="margin-top:6px;"><xsl:value-of select="pubDate" /></div>
          </div>
        </xsl:for-each>
      </body>
    </html>
  </xsl:template>
</xsl:stylesheet>
