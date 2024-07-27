install.packages("pdftools")
library("pdftools")
pdf.file <- "http://arxiv.org/pdf/1403.2805.pdf"
setwd("D:/Proyectos/Proyecto bomberos/bomberos-gye/pdf-text/")
download.file(pdf.file, destfile = "sample.pdf", mode = "wb")
pdf.text <- pdftools::pdf_text("sample.pdf")
cat(pdf.text[[2]])
library(stringr)
res<-data.frame(str_detect(pdf.text,"Relational data: nested records"))
colnames(res)<-"Result"
res<-subset(res,res$Result==TRUE)
row.names(res)