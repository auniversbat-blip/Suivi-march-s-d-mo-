package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.MarcheStatut
import com.example.data.model.MarcheWithChecklist
import java.io.File
import java.io.FileOutputStream

data class ReportSummary(
    val totalCount: Int,
    val averageProgressPct: Int,
    val completedCount: Int,
    val overdueCount: Int,
    val inProgressCount: Int,
    val totalBudgetDh: Long,
    val totalChecklistReceived: Int,
    val totalChecklistExpected: Int
)

object ReportExporter {

    fun computeSummary(
        marches: List<MarcheWithChecklist>,
        referenceDate: DemoDate
    ): ReportSummary {
        val total = marches.size
        val avg = if (total == 0) 0 else Math.round(marches.map { it.marche.avancementPct }.average()).toInt()
        val completed = marches.count { it.statut(referenceDate) == MarcheStatut.ACHEVE }
        val overdue = marches.count { it.statut(referenceDate) == MarcheStatut.EN_RETARD }
        val inProgress = marches.count { it.statut(referenceDate) == MarcheStatut.EN_COURS }
        val totalBudget = marches.sumOf { it.marche.montantDh }
        val receivedDocs = marches.sumOf { it.checklistReceivedCount }
        val expectedDocs = marches.sumOf { it.checklistTotalCount }
        return ReportSummary(
            totalCount = total,
            averageProgressPct = avg,
            completedCount = completed,
            overdueCount = overdue,
            inProgressCount = inProgress,
            totalBudgetDh = totalBudget,
            totalChecklistReceived = receivedDocs,
            totalChecklistExpected = expectedDocs
        )
    }

    fun buildPlainTextReport(
        marches: List<MarcheWithChecklist>,
        referenceDate: DemoDate,
        organizationLabel: String,
        authorLabel: String
    ): String {
        val summary = computeSummary(marches, referenceDate)
        val sb = StringBuilder()
        sb.appendLine("RAPPORT HEBDOMADAIRE — SUIVI MARCHÉS DÉMO")
        sb.appendLine("Organisation : $organizationLabel")
        sb.appendLine("Service : $authorLabel")
        sb.appendLine("Date de référence : ${referenceDate.toFr()}")
        sb.appendLine("Note : Données 100 % fictives et hors ligne.")
        sb.appendLine("========================================")
        sb.appendLine("INDICATEURS CLÉS")
        sb.appendLine("- Nombre de marchés : ${summary.totalCount}")
        sb.appendLine("- Avancement moyen : ${FormatUtils.formatPercent(summary.averageProgressPct)}")
        sb.appendLine("- Marchés achevés : ${summary.completedCount}")
        sb.appendLine("- Marchés en retard : ${summary.overdueCount}")
        sb.appendLine("- Budget total : ${FormatUtils.formatMontantDh(summary.totalBudgetDh)}")
        sb.appendLine("- Pièces dossier : ${summary.totalChecklistReceived}/${summary.totalChecklistExpected}")
        sb.appendLine("----------------------------------------")
        sb.appendLine("DÉTAIL DES MARCHÉS")
        marches.forEach { item ->
            val m = item.marche
            val statut = item.statut(referenceDate)
            val retard = item.retardJours(referenceDate)
            val statutLabel = when (statut) {
                MarcheStatut.ACHEVE -> "Achevé"
                MarcheStatut.EN_RETARD -> "Retard $retard j"
                MarcheStatut.EN_COURS -> "En cours"
            }
            sb.appendLine("• ${m.reference} — ${m.objet}")
            sb.appendLine("  Commune : ${m.commune} | Entreprise : ${m.entreprise}")
            sb.appendLine("  Montant : ${FormatUtils.formatMontantDh(m.montantDh)} | OS : ${item.dateOsFr} | Exp. : ${item.expirationDateFr}")
            sb.appendLine("  Avancement : ${FormatUtils.formatPercent(m.avancementPct)} | Statut : $statutLabel | Dossier : ${item.checklistReceivedCount}/8")
        }
        sb.appendLine("========================================")
        sb.appendLine("TOTAUX VÉRIFIÉS")
        sb.appendLine("Total marchés : ${summary.totalCount} (${summary.completedCount} achevés, ${summary.inProgressCount} en cours, ${summary.overdueCount} en retard)")
        sb.appendLine("Total montant : ${FormatUtils.formatMontantDh(summary.totalBudgetDh)}")
        sb.appendLine("Moyenne avancement : ${FormatUtils.formatPercent(summary.averageProgressPct)}")
        return sb.toString()
    }

    fun generatePdfDocument(
        marches: List<MarcheWithChecklist>,
        referenceDate: DemoDate,
        organizationLabel: String,
        authorLabel: String
    ): PdfDocument {
        val summary = computeSummary(marches, referenceDate)
        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 32f

        val navy = Color.parseColor("#0B3C5D")
        val cyan = Color.parseColor("#0E7C86")
        val orange = Color.parseColor("#E67E22")
        val red = Color.parseColor("#C62828")
        val green = Color.parseColor("#1B7F4B")
        val textDark = Color.parseColor("#132638")
        val textMuted = Color.parseColor("#546B82")
        val borderGray = Color.parseColor("#D6E0EA")
        val bgLight = Color.parseColor("#F3F6FA")

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
            color = borderGray
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DCE8F2")
            textSize = 9.5f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navy
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textDark
            textSize = 8f
        }
        val cellBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textDark
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 7.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 7.5f
        }

        val colWidths = floatArrayOf(58f, 76f, 84f, 72f, 64f, 44f, 42f, 91f) // sum = 531
        val headers = listOf("Réf.", "Commune", "Entreprise", "Montant", "Expiration", "Avanc.", "Dossier", "Statut")

        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas: Canvas = page.canvas

        fun drawHeader(): Float {
            fillPaint.color = navy
            canvas.drawRoundRect(RectF(margin, margin, pageWidth - margin, margin + 78f), 8f, 8f, fillPaint)
            fillPaint.color = orange
            canvas.drawRect(margin, margin + 74f, pageWidth - margin, margin + 78f, fillPaint)

            canvas.drawText("RAPPORT HEBDOMADAIRE — SUIVI MARCHÉS", margin + 16f, margin + 28f, titlePaint)
            canvas.drawText("$organizationLabel  •  $authorLabel", margin + 16f, margin + 47f, subTitlePaint)
            canvas.drawText(
                "Date de référence : ${referenceDate.toFr()}  •  Données 100 % fictives (Démo hors ligne)",
                margin + 16f,
                margin + 63f,
                subTitlePaint
            )
            return margin + 96f
        }

        fun drawTableHeader(yStart: Float): Float {
            fillPaint.color = cyan
            canvas.drawRect(margin, yStart, pageWidth - margin, yStart + 22f, fillPaint)
            var x = margin
            headers.forEachIndexed { i, h ->
                canvas.drawText(h, x + 5f, yStart + 14f, headerTextPaint)
                x += colWidths[i]
            }
            return yStart + 22f
        }

        var y = drawHeader()

        // KPI row
        val kpiGap = 8f
        val kpiWidth = (pageWidth - 2 * margin - 3 * kpiGap) / 4f
        val kpis = listOf(
            Triple("MARCHÉS", "${summary.totalCount}", navy),
            Triple("AVANC. MOYEN", FormatUtils.formatPercent(summary.averageProgressPct), cyan),
            Triple("ACHEVÉS", "${summary.completedCount}", green),
            Triple("EN RETARD", "${summary.overdueCount}", red)
        )
        kpis.forEachIndexed { idx, (label, value, accent) ->
            val left = margin + idx * (kpiWidth + kpiGap)
            val rect = RectF(left, y, left + kpiWidth, y + 48f)
            fillPaint.color = bgLight
            canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
            strokePaint.color = borderGray
            canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
            fillPaint.color = accent
            canvas.drawRect(left, y, left + 4f, y + 48f, fillPaint)
            val lPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 7f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val vPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(label, left + 12f, y + 17f, lPaint)
            canvas.drawText(value, left + 12f, y + 37f, vPaint)
        }
        y += 66f

        canvas.drawText("Tableau récapitulatif des marchés", margin, y, sectionPaint)
        y += 10f
        y = drawTableHeader(y)

        marches.forEachIndexed { index, item ->
            if (y > pageHeight - 100f) {
                canvas.drawText(
                    "Suivi Marchés Démo (fictif) — Page $pageNumber",
                    margin,
                    pageHeight - 20f,
                    footerPaint
                )
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = drawTableHeader(margin)
            }

            val m = item.marche
            val rowHeight = 28f
            fillPaint.color = if (index % 2 == 0) Color.WHITE else bgLight
            canvas.drawRect(margin, y, pageWidth - margin, y + rowHeight, fillPaint)
            canvas.drawLine(margin, y + rowHeight, pageWidth - margin, y + rowHeight, strokePaint)

            val statut = item.statut(referenceDate)
            val retard = item.retardJours(referenceDate)
            val statusText = when (statut) {
                MarcheStatut.ACHEVE -> "Achevé"
                MarcheStatut.EN_RETARD -> "Retard $retard j"
                MarcheStatut.EN_COURS -> "En cours"
            }
            val statusColor = when (statut) {
                MarcheStatut.ACHEVE -> green
                MarcheStatut.EN_RETARD -> red
                MarcheStatut.EN_COURS -> cyan
            }

            val values = listOf(
                m.reference,
                m.commune.take(15),
                m.entreprise.take(16),
                FormatUtils.formatMontantDh(m.montantDh).replace('\u00A0', ' '),
                item.expirationDateFr,
                "${m.avancementPct}%",
                "${item.checklistReceivedCount}/8",
                statusText
            )

            var x = margin
            values.forEachIndexed { colIdx, value ->
                val paint = when (colIdx) {
                    0 -> cellBoldPaint
                    7 -> Paint(cellBoldPaint).apply { color = statusColor }
                    else -> cellPaint
                }
                canvas.drawText(value, x + 5f, y + 17f, paint)
                x += colWidths[colIdx]
            }
            y += rowHeight
        }

        // Totals row
        if (y > pageHeight - 90f) {
            canvas.drawText("Suivi Marchés Démo (fictif) — Page $pageNumber", margin, pageHeight - 20f, footerPaint)
            document.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = document.startPage(pageInfo)
            canvas = page.canvas
            y = margin
        }

        y += 8f
        val totalsRect = RectF(margin, y, pageWidth - margin, y + 48f)
        fillPaint.color = Color.parseColor("#E8F0F6")
        canvas.drawRoundRect(totalsRect, 6f, 6f, fillPaint)
        strokePaint.color = navy
        canvas.drawRoundRect(totalsRect, 6f, 6f, strokePaint)

        val tTitle = Paint(cellBoldPaint).apply { color = navy; textSize = 9.5f }
        canvas.drawText("TOTAUX VÉRIFIÉS", margin + 12f, y + 18f, tTitle)
        canvas.drawText(
            "Marchés : ${summary.totalCount} (${summary.completedCount} achevés • ${summary.inProgressCount} en cours • ${summary.overdueCount} en retard)   |   " +
                "Budget : ${FormatUtils.formatMontantDh(summary.totalBudgetDh).replace('\u00A0', ' ')}   |   " +
                "Moy. : ${summary.averageProgressPct}%   |   Dossier : ${summary.totalChecklistReceived}/${summary.totalChecklistExpected}",
            margin + 12f,
            y + 35f,
            cellPaint
        )

        canvas.drawText(
            "Document généré localement par Suivi Marchés Démo (100 % fictif) — Page $pageNumber",
            margin,
            pageHeight - 20f,
            footerPaint
        )
        document.finishPage(page)
        return document
    }

    fun shareTextReport(
        context: Context,
        marches: List<MarcheWithChecklist>,
        referenceDate: DemoDate,
        organizationLabel: String,
        authorLabel: String
    ) {
        val text = buildPlainTextReport(marches, referenceDate, organizationLabel, authorLabel)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.report_share_subject))
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.report_share_text))
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun sharePdfReport(
        context: Context,
        marches: List<MarcheWithChecklist>,
        referenceDate: DemoDate,
        organizationLabel: String,
        authorLabel: String
    ): Boolean {
        return try {
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val pdfFile = File(reportsDir, "rapport_suivi_marches_demo.pdf")
            val document = generatePdfDocument(marches, referenceDate, organizationLabel, authorLabel)
            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
            document.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.report_share_subject))
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, context.getString(R.string.report_share_pdf))
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun printReport(
        context: Context,
        marches: List<MarcheWithChecklist>,
        referenceDate: DemoDate,
        organizationLabel: String,
        authorLabel: String
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = context.getString(R.string.report_print_job)
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("rapport_suivi_marches_demo.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                    return
                }
                try {
                    val doc = generatePdfDocument(marches, referenceDate, organizationLabel, authorLabel)
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        doc.writeTo(out)
                    }
                    doc.close()
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }
}
