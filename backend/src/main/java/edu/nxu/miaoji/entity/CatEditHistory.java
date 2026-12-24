package edu.nxu.miaoji.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * 档案协作编辑留痕：仅追加，不提供更新或删除接口；随档案级联清理。
 */
@Entity
@Table(name = "cat_edit_history")
public class CatEditHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cat_id", nullable = false)
    private Cat cat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "editor_id", nullable = false)
    private User editor;

    @Column(name = "changed_fields", nullable = false, length = 500)
    private String changedFields;

    @Column(name = "change_detail", nullable = false, columnDefinition = "TEXT")
    private String changeDetail;

    @Column(name = "edited_at", nullable = false)
    private LocalDateTime editedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Cat getCat() { return cat; }
    public void setCat(Cat cat) { this.cat = cat; }
    public User getEditor() { return editor; }
    public void setEditor(User editor) { this.editor = editor; }
    public String getChangedFields() { return changedFields; }
    public void setChangedFields(String changedFields) { this.changedFields = changedFields; }
    public String getChangeDetail() { return changeDetail; }
    public void setChangeDetail(String changeDetail) { this.changeDetail = changeDetail; }
    public LocalDateTime getEditedAt() { return editedAt; }
    public void setEditedAt(LocalDateTime editedAt) { this.editedAt = editedAt; }
}
