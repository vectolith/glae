import SwiftUI
import XCTest
@testable import VectolithUIUX

final class VLContractTests: XCTestCase {
    func testPaletteIsBlackAndWhite() {
        XCTAssertNotEqual(VLColor.black, VLColor.white)
    }

    func testRadiiMatchSpec() {
        XCTAssertEqual(VLRadius.card, 16)
        XCTAssertEqual(VLRadius.pill, 999)
        XCTAssertEqual(VLRadius.small, 4)
    }

    func testDesignTokensMatchSpec() {
        XCTAssertEqual(VLSpace.s1, 4)
        XCTAssertEqual(VLSpace.s8, 32)
        XCTAssertEqual(VLMotion.fast, 0.12, accuracy: 0.0001)
        XCTAssertEqual(VLTypography.title, 20)
        XCTAssertEqual(VLFocus.width, 2)
    }

    /// Compile-level contract: every component spec is backed by a public `VL<Name>` view.
    func testEveryComponentTypeExists() {
        let types: [Any.Type] = [
        VLAccountChip.self, VLActionSheet.self, VLAlert.self, VLAudioRecorder.self, VLAvatarStack.self, VLAvatar.self,
        VLBadge.self, VLBanner.self, VLBottomNav.self, VLBreadcrumb.self, VLButton.self, VLCalendar.self,
        VLCard.self, VLChart.self, VLCheckbox.self, VLChecklist.self, VLChip.self, VLCoachMark.self,
        VLCodeBlock.self, VLComposer.self, VLConfirmDialog.self, VLContextMenu.self, VLCopyField.self, VLDataGrid.self,
        VLPasswordField.self, VLPhoneInput.self, VLCurrencyField.self, VLUnitField.self, VLRangeSlider.self, VLCombobox.self, VLMultiSelectList.self, VLWeekStrip.self, VLReactionBar.self, VLMessageReactions.self, VLAttachmentTile.self, VLVoiceNoteBubble.self, VLLinkPreviewCard.self, VLChatListItem.self, VLPhotoCarousel.self, VLBarChart.self, VLDonutChart.self, VLSparkline.self, VLHeatmap.self, VLGoalRing.self, VLPriceRow.self, VLOrderStatusTracker.self, VLSettingsRow.self, VLPresenceDot.self, VLErrorState.self, VLRetryBanner.self, VLConnectivityPill.self, VLLiveDot.self, VLWizardHeader.self, VLTimerRing.self,
        VLDatePicker.self, VLDrawer.self, VLDropdownMenu.self, VLEmptyState.self, VLFileDrop.self, VLFloatingActionButton.self,
        VLFocusRing.self, VLFooter.self, VLGlassSurface.self, VLImageTile.self, VLKbd.self, VLKeyValueList.self,
        VLLineLoader.self, VLLineScroller.self, VLListRow.self, VLMapPinCard.self, VLMarkdownView.self, VLMarquee.self,
        VLMascot.self, VLMediaGallery.self, VLMessageBubble.self, VLNotificationItem.self, VLNumberField.self, VLOfflineBanner.self,
        VLOTPField.self, VLPageDots.self, VLPageHeader.self, VLPagination.self, VLPinPad.self, VLPopover.self,
        VLProfileHeader.self, VLProgressLine.self, VLProgressRing.self, VLPullToRefresh.self, VLQRPanel.self, VLRadio.self,
        VLRating.self, VLResizablePanel.self, VLSafeAreaInset.self, VLScrollShade.self, VLScrollableTabs.self, VLSearchBar.self,
        VLSectionHeader.self, VLSegmentedControl.self, VLSegmentedTabs.self, VLSegmentedToggle.self, VLSelect.self, VLSheet.self,
        VLSidebar.self, VLSkeleton.self, VLSlider.self, VLSnackbar.self, VLSplitView.self, VLStatTile.self,
        VLStatusPill.self, VLStepList.self, VLStepper.self, VLSwipeAction.self, VLSyncIndicator.self, VLTable.self,
        VLTagsInput.self, VLTerminal.self, VLTextArea.self, VLTextField.self, VLTimePicker.self, VLTimeline.self,
        VLToast.self, VLToggle.self, VLTokenIcon.self, VLTooltip.self, VLTopBar.self, VLTreeView.self,
        VLTypingDots.self, VLVerifiedMark.self, VLVideoPlayer.self, VLWebViewFrame.self, VLWordmark.self,
        VLDateRangePicker.self,
        VLFilterBar.self,
        VLSortMenu.self,
        VLSortableChipRow.self,
        VLSearchSuggestionRow.self,
        VLStickyHeader.self,
        VLGroupedList.self,
        VLSectionFooter.self,
        VLFootnote.self,
        VLToolbarBar.self,
        VLBottomActionBar.self,
        VLProductCard.self,
        VLCartLine.self,
        VLCouponField.self,
        VLPaymentMethodRow.self,
        VLReceiptCard.self,
        VLPlanCard.self,
        VLSubscriptionRow.self,
        VLUsageCard.self,
        VLReviewCard.self,
        VLStarSummary.self,
        VLNewsCard.self,
        VLEventCard.self,
        VLLeaderboardRow.self,
        VLContactCard.self,
        VLPersonRow.self,
        VLQuoteBlock.self,
        VLInfoPanel.self,
        VLLoadingOverlay.self,
        VLProgressSteps.self,
        VLShareSheet.self,
        VLLightbox.self,
        VLStoryViewer.self,
        VLStickerPicker.self,
        VLImageCropper.self,
        VLMediaMosaic.self,
        VLFlashcard.self,
        VLPollCard.self,
        VLQuizCard.self,
        VLRatingPrompt.self,
        VLSurveyScale.self,
        VLFeedbackForm.self,
        VLFormErrorSummary.self,
        VLUpdatePrompt.self,
        VLPaywallSheet.self,
        VLPaywallBanner.self,
        VLComparisonTable.self,
        VLMapPreviewCard.self,
        VLTrackingCard.self,
        VLTripCard.self,
        VLNoteEditor.self,
        VLTaskRow.self,
        VLReminderRow.self,
        VLFolderRow.self,
        VLFileCard.self,
        VLUploadProgress.self,
        VLStopwatchDisplay.self,
        VLDragReorderList.self,
        VLFloatingPanel.self,
        VLKeyboardShortcutSheet.self,
        VLBrandMark.self,
        VLBalanceCard.self,
        VLTransactionRow.self,
        VLCurrencyPicker.self,
        VLExchangeRateRow.self,
        VLAssetRow.self,
        VLStoreCard.self,
        VLDealBadge.self,
        VLWishlistButton.self,
        VLSizeSelector.self,
        VLOrderItemRow.self,
        VLFollowButton.self,
        VLCommentItem.self,
        VLMentionChip.self,
        VLHashtagChip.self,
        VLThreadLine.self,
        VLCallControls.self,
        VLCallParticipantTile.self,
        VLRecordingIndicator.self,
        VLVoiceWaveform.self,
        VLMissedCallRow.self,
        VLAgendaRow.self,
        VLMeetingLinkRow.self,
        VLAttendeeRow.self,
        VLTimeSlotGrid.self,
        VLBookingCard.self,
        VLPermissionRow.self,
        VLSecurityKeyRow.self,
        VLTwoFactorRow.self,
        VLSessionRow.self,
        VLDeviceRow.self,
        VLDiffView.self,
        VLLogViewer.self,
        VLStackTraceBlock.self,
        VLJSONViewer.self,
        VLApiEndpointRow.self,
        VLEnvVarRow.self,
        VLApiKeyRow.self,
        VLIconGrid.self,
        VLBranchSelector.self,
        VLCommitRow.self,
        VLPullRequestCard.self,
        VLPipelineSteps.self,
        VLTestResultRow.self,
        VLWorkoutRow.self,
        VLStreakCalendar.self,
        VLWaterTracker.self,
        VLMedicationRow.self,
        VLHeartRateChart.self,
        VLCommandPalette.self,
        VLIssueRow.self,
        VLWebhookRow.self,
        VLRepoCard.self,
        VLInstallCommand.self,
        VLDependencyRow.self,
        VLOutlinePanel.self,
        VLTraceSpan.self,
        VLReviewComment.self,
        VLPackageCard.self,
        VLCoverageBar.self,
        VLBuildStatusBadge.self,
        VLAmountKeypad.self,
        VLInvoiceCard.self,
        VLBudgetMeter.self,
        VLTipSelector.self,
        VLRefundStatus.self,
        VLAddressCard.self,
        VLShippingOptionRow.self,
        VLPriceBreakdown.self,
        VLStorageMeter.self,
        VLSubtaskList.self,
        VLDueDateChip.self,
        VLChatDateDivider.self,
        VLSystemMessageRow.self,
        VLReadReceipt.self,
        VLDateChip.self,
        VLCountdownDisplay.self,
        VLPasswordStrength.self,
        VLSignaturePad.self,
        VLCountryPicker.self,
        VLColorPicker.self,
        VLCameraControls.self,
        VLGaugeChart.self,
        VLFunnelChart.self,
        VLBulletChart.self,
        VLUptimeBar.self,
        VLCompositionBar.self,
        VLAccordion.self,
        VLCardFace.self,
        VLSplitBillRow.self,
        VLBoardingPass.self,
        VLSeatMap.self,
        VLSleepChart.self,
        VLMealRow.self,
        VLVideoTrimmer.self,
        VLIndexScrubber.self,
        VLReplyPreview.self,
        VLPinnedBanner.self,
        VLRecoveryCodes.self,
        VLLoginAlert.self,
        VLCodeTabs.self,
        VLBundleCard.self,
        VLAvailabilityGrid.self,
        VLKanbanColumn.self,
        VLVaccineRow.self,
        ]
        XCTAssertEqual(types.count, 296)
    }

    /// Smoke test: the shared building blocks construct without a host app.
    func testRepresentativeViewsConstruct() {
        _ = VLGlassSurface(.surface) { Color.clear }
        _ = VLButton(title: "Continue") {}
        _ = VLBadge("12")
        _ = VLTextField("Write a message", text: .constant(""))
        _ = VLToggle("Live updates", isOn: .constant(true))
        _ = VLSlider(value: .constant(0.5))
        _ = VLProgressLine(value: 0.6)
        _ = VLKbd("⌘", "K")
        _ = VLStatusPill("Live", status: .live)
        _ = VLChart(points: [24, 31, 28])
        _ = VLEmptyState(reason: .noResults, message: "No results")
        _ = VLIconGridItem(name: "terminal", icon: .terminal)
        _ = VLNavItem(id: "home", title: "Home", icon: .home)
    }
}
