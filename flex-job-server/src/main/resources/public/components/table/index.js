function Table(option = {}) {
    const DEFAULT_OPTIONS = {
        id: 'table-container'
    }

    function handleValue(item, field) {
        if (item == null) {
            return item
        }
        let result = item
        let farr = field.split(".")
        let f
        while ((f = farr.shift()) !== undefined) {
            if (result == null) {
                break;
            }
            if (f) {
                result = result[f]
            }
        }
        return result
    }

    const plugins = [
        {
            name: 'text-align',
            decorate: function (options) {
                const {
                    columns,
                    align = 'center',
                    valign = 'middle',
                    halign = 'center',
                    falign = 'center'
                } = options
                for (let column of columns) {
                    if (!column.align) {
                        column.align = align
                    }
                    if (!column.valign) {
                        column.valign = valign
                    }
                    if (!column.halign) {
                        column.halign = halign
                    }
                    if (!column.falign) {
                        column.falign = falign
                    }
                }
            }
        },
        {
            name: 'value-handle',
            decorate: function (options) {
                const {columns} = options
                for (let column of columns) {
                    if (column.checkbox === true) {
                        continue
                    }
                    const {field, formatter} = column
                    if (typeof formatter === 'function') {
                        column.formatter = function (val, row, index) {
                            return formatter(handleValue(row, field), row, index)
                        }
                    } else {
                        column.formatter = function (val, row, index) {
                            const handledValue = handleValue(row, field);
                            return handledValue == null ? '-' : handledValue
                        }
                    }
                }
            }
        },
        {
            name: 'context-path-handle',
            decorate: function (options) {
                const {url} = options
                let pathname = location.pathname;
                let i = pathname.lastIndexOf('/')
                if (i > 0) {
                    options.url = pathname.substring(0, i) + url
                }
            }
        },
        {
            name: "cell-title",
            decorate: function (options) {
                const {columns} = options
                for (let column of columns) {
                    if (column.checkbox === true) {
                        continue
                    }
                    if (!column.titleTooltip) {
                        column.titleTooltip = column.title
                    }
                    const {formatter, field, fullShow} = column
                    if (formatter && typeof formatter === 'function') {
                        if (fullShow === true) {
                            column.formatter = function (val, row, index) {
                                let render = formatter(val, row, index)
                                return `<div style="white-space: normal">${render}</div>`
                            }
                        }
                        // 操作列不做处理
                        if ('handle' === field) {
                            continue;
                        }
                        column.formatter = function (val, row, index) {
                            let render = formatter(val, row, index)
                            if (typeof render === 'string') {
                                let title
                                if (render.charAt(0) === "<") {
                                    title = $(render).text()
                                    if (!title) {
                                        return render
                                    }
                                } else {
                                    title = render
                                }
                                return `<span class="tooltip-item" data-toggle="tooltip" data-placement="bottom" title='${title}'>${render}</span>`
                            }
                            return render
                        }
                    } else {
                        column.formatter = function (val, row, index) {
                            if (val != null) {
                                return `<span class="tooltip-item" data-toggle="tooltip" data-placement="bottom" title="${val}">${val}</span>`
                            } else {
                                return '-'
                            }
                        }
                    }
                }
            }
        },
        {
            name: "search",
            decorate: function (options) {
                const {searchable = true, showSearchBtn = true, columns = []} = options
                if (searchable === true) {
                    Object.assign(this, {
                        getSearchParam: function () {
                            let inputs = $(this.container).find('.form-input')
                            const result = {}
                            for (let input of inputs) {
                                const key = input.getAttribute('name')
                                let value = input.value
                                if ($(input).data('fuzzy') === true && value) {
                                    value = '%' + value + '%'
                                }
                                result[key] = value
                            }
                            return result
                        },
                        resetSearchParam: function () {
                            $(this.container).find('.form-input').val('').trigger('change')
                        },
                        search() {
                            this.query(this.getSearchParam())
                        }
                    })
                    const destroy = this.destroy
                    this.destroy = function () {
                        if (this.searchContainer != null) {
                            this.searchContainer.remove()
                        }
                        destroy.call(this)
                    }
                    let that = this
                    const selectConfigs = []
                    this.searchContainer = document.createElement('div')
                    this.searchContainer.className = 'search-block'
                    const formElement = document.createElement('form')
                    formElement.className = 'form-inline'
                    formElement.setAttribute('role', 'form')
                    const searchColumns = columns.filter(item => item.field && item.searchable)
                    if (searchColumns.length > 0) {
                        let row
                        for (let i = 0; i < searchColumns.length; i++) {
                            if (i % 3 === 0) {
                                row = document.createElement('div')
                                row.className = 'row'
                                formElement.appendChild(row)
                            }
                            let searchColumn = searchColumns[i]
                            const rowItem = document.createElement('div')
                            rowItem.className = 'form-group form-item col-md-4'
                            const field = searchColumn.field
                            const identify = "__" + field
                            const labelElement = document.createElement('label')
                            labelElement.className = 'form-label'
                            labelElement.setAttribute("for", identify)
                            labelElement.innerText = searchColumn.title
                            const searchable = searchColumn.searchable
                            let inputElement
                            if (searchable === true || searchable.type === 'input' || searchable.type == null) {
                                inputElement = document.createElement('input')
                                if (searchable.fuzzy === true) {
                                    $(inputElement).data('fuzzy', true)
                                }
                            } else if (searchable.type === 'select') {
                                inputElement = document.createElement('select')
                                let placeholder = '请选择' + searchColumn.title
                                const config = {placeholder, allowClear: true}
                                if (searchable.ajax) {
                                    const {
                                        url,
                                        type = 'GET',
                                        searchKey = 'searchKey',
                                        processResults
                                    } = searchable.ajax
                                    Object.assign(config, {
                                        language: "zh-CN",
                                        ajax: {
                                            type,
                                            url,
                                            data: function (params) {
                                                return {
                                                    [searchKey]: params.term
                                                }
                                            },
                                            processResults: function (data) {
                                                if (typeof processResults === 'function') {
                                                    let results = processResults(data)
                                                    if (results) {
                                                        return {results}
                                                    }
                                                }
                                                return {results: data}
                                            }
                                        }
                                    })
                                } else if (searchable.options) {
                                    let data = searchable.options || []
                                    data.unshift({id: '', text: ''})
                                    Object.assign(config, {
                                        data: searchable.options || []
                                    })
                                    // let optionElement = document.createElement("option")
                                    // optionElement.style.display = 'none'
                                    // inputElement.appendChild(optionElement)
                                }
                                selectConfigs.push({selector: identify, config})
                            } else if(searchable.type === 'date') {
                                inputElement = document.createElement('input')
                                inputElement.type = 'date'
                                inputElement.placeholder = '请选择' + searchColumn.title
                            }
                            inputElement.className = 'form-control form-input'
                            inputElement.setAttribute('id', identify)
                            inputElement.setAttribute('name', searchColumn.field)
                            rowItem.appendChild(labelElement)
                            rowItem.appendChild(inputElement)
                            row.appendChild(rowItem)
                        }

                        if (showSearchBtn) {
                            const queryItem = document.createElement('div')
                            let className = 'form-group form-item col-md-4'
                            let offset = 0
                            const length = searchColumns.length
                            const mode = length % 3
                            if (mode === 1) {
                                offset = 4
                            } else if (mode === 0) {
                                row = document.createElement('div')
                                row.className = 'row'
                                formElement.appendChild(row)
                                offset = 8
                            }
                            if (offset > 0) {
                                className += ' col-md-offset-' + offset
                            }
                            queryItem.className = className
                            queryItem.style.textAlign = 'center'
                            const queryBtn = document.createElement('button')
                            queryBtn.className = 'btn-primary btn'
                            queryBtn.onclick = function (e) {
                                that.search()
                                e.preventDefault()
                            }
                            queryBtn.innerText = '查询'
                            const resetBtn = document.createElement('button')
                            resetBtn.className = 'btn-danger btn'
                            resetBtn.onclick = function (e) {
                                that.resetSearchParam()
                                e.preventDefault()
                            }
                            resetBtn.innerText = '重置'
                            resetBtn.style.marginLeft = '8px'
                            queryItem.appendChild(queryBtn)
                            queryItem.appendChild(resetBtn)
                            row.appendChild(queryItem)
                        }

                        this.searchContainer.appendChild(formElement)
                        container.insertBefore(this.searchContainer, this.toolbar)

                        for (let {selector, config} of selectConfigs) {
                            $('#' + selector).select2(config)
                        }
                    }
                }
            }
        },
        {
            name: 'default-column-width',
            decorate: function (options) {
                const {columns, defaultColumnWidth} = options
                if (defaultColumnWidth != null) {
                    for (let column of columns) {
                        if (!column.width) {
                            column.width = defaultColumnWidth
                        }
                    }
                }
            }
        }
    ]

    const tableClass = 'sched-table'
    const _table = '.table'
    let id
    if (typeof option === "string") {
        id = option
    } else {
        const options = Object.assign({}, DEFAULT_OPTIONS, option)
        id = options.id
    }
    if (typeof $ === 'undefined') {
        throw new Error("Table组件需要依赖JQuery")
    }
    const idSelector = '#' + id
    let container = document.getElementById(id)
    if (container == null) {
        container = document.createElement('div')
        container.setAttribute('id', id)
        document.body.appendChild(container)
    }
    container.classList.add(tableClass)
    const tableSelector = idSelector + '>' + _table
    let table = document.querySelector(tableSelector)
    if (table == null) {
        table = document.createElement('table')
        table.className = _table
        table.style.tableLayout = 'fixed'
        container.appendChild(table)
    }
    let $table = $(table)
    let that = this
    let pageSize = 10
    let queryObject = {}
    Object.assign(this, {
        container,
        element: table,
        $table,
        registerPlugin(plugin) {
            plugins.push(plugin)
        },
        initialize: function (config) {
            const _toolbar = '.toolbar'
            const toolbarSelector = idSelector + ' > ' + _toolbar
            let toolbar = document.querySelector(toolbarSelector)
            if (toolbar == null) {
                toolbar = document.createElement('div')
                toolbar.className = 'toolbar'
                container.insertBefore(toolbar, this.element)
            }
            this.toolbar = toolbar
            for (let plugin of plugins) {
                if (plugin && typeof plugin.decorate === 'function') {
                    plugin.decorate.call(this, config)
                }
            }
            const {
                data,
                columns = [],
                buttons,
                url,
                method = 'GET',
                contentType = 'application/json',
                showRefresh = true,
                showToggle = true,
                showFullscreen = true,
                onQueryParams,
                onRefresh,
                responseHandler,
                onLoadSuccess,
                onPostBody,
                resizable = true,
                uniqueId = 'id',
                pagination = true,
                pageList = [5, 10, 20, 50, 100],
                formatNoMatches
            } = config

            if (buttons && buttons.length > 0) {
                for (let button of buttons) {
                    const btn = document.createElement('button');
                    btn.classList.add('btn', 'btn-' + button.type)
                    btn.style.marginRight = '5px'
                    btn.innerText = button.text
                    btn.onclick = function () {
                        if (typeof button.onclick === 'function') {
                            button.onclick(that)
                        }
                    }
                    toolbar.appendChild(btn)
                }
            }
            let queryParam = {limit: pageSize, offset: 0}
            let baseConfig = {
                uniqueId,
                // resizable,
                toolbar: toolbarSelector,              //工具按钮用哪个容器
                striped: true,
                smartDisplay: false,
                showRefresh,
                showToggle,
                showFullscreen,
                pagination: true,
                columns,
                queryParams: function (params) {
                    let result;
                    if (typeof onQueryParams === 'function') {
                        result = onQueryParams(params)
                    } else {
                        result = params
                    }
                    Object.assign(result, queryObject, params)
                    return result
                },
                responseHandler: function (res) {
                    if (typeof responseHandler === 'function') {
                        return responseHandler(res)
                    } else {
                        console.log('response', res)
                        if (res.success === true) {
                            return res.data
                        }
                        return {
                            rows: [],
                            total: 0
                        }
                    }
                },
                onRefresh(params) {
                    if (typeof onRefresh === 'function') {
                        onRefresh(params)
                    } else {
                        console.log('refresh-params', params)
                    }
                },
                onLoadSuccess(data) {
                    if (typeof onLoadSuccess === 'function') {
                        return onLoadSuccess(data)
                    }
                },
                onPostBody() {
                    $("[data-toggle='tooltip']").tooltip()
                    if (typeof onPostBody === 'function') {
                        return onPostBody()
                    }
                }
            }
            if (typeof formatNoMatches === 'function') {
                baseConfig.formatNoMatches = formatNoMatches
            }
            if (data != null) {
                Object.assign(baseConfig, {
                    data,
                    pagination,
                    sidePagination: "client"
                })
            } else {
                Object.assign(baseConfig, {
                    url,                      //请求后台的URL（*）
                    method,                      //请求方式（*）
                    pagination,
                    contentType,
                    sidePagination: "server",           //分页方式：client客户端分页，server服务端分页（*）
                    pageNumber: 1,                      //初始化加载第一页，默认第一页,并记录
                    pageSize,                     //每页的记录行数（*）
                    pageList,
                    clickToSelect: true,
                    // showColumns: true,
                })
            }
            $table.bootstrapTable(baseConfig)
            if (resizable === true) {
                $table.colResizable({
                    liveDrag: true,//拖动列时更新表布局
                    gripInnerhtml: "<div class='grip'></div>",
                    draggingClass: "dragging",
                    resizeMode: 'fit'
                    // resizeMode:'overflow'//允许溢出父容器
                })
            }
        },
        query(param) {
            queryObject = param
            this.refresh()
        },
        getSelections() {
            return $table.bootstrapTable('getSelections')
        },
        refresh() {
            $table.bootstrapTable('refresh', {pageNumber: 1, pageSize})
        },
        reload() {
            $table.bootstrapTable('refresh')
        },
        remove(param) {
            $table.bootstrapTable('remove', param)
        },
        append(data) {
            $table.bootstrapTable('append', data)
        },
        prepend(data) {
            $table.bootstrapTable('prepend', data)
        },
        loadData(data) {
            $table.bootstrapTable('load', data)
        },
        destroy() {
            if (this.element != null) {
                this.element.removeAttribute("id")
            }
            $table.bootstrapTable('destroy')
        }
    })
}
